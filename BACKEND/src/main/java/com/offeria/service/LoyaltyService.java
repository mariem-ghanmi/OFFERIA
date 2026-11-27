package com.offeria.service;

import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import com.offeria.util.TokenUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Programme de fidélité. Les points ne sont attribués que pour des opérations réellement validées par le serveur
 * (e-mail confirmé, réservation terminée, avis publié). La contrainte unique (source, type) en base et la vérification
 * préalable empêchent toute double attribution ; le compte est verrouillé en écriture pendant chaque opération.
 */
@Service
public class LoyaltyService {
    private final LoyaltyAccountRepository accounts;
    private final LoyaltyTransactionRepository txs;
    private final LoyaltyLevelRepository levels;
    private final RewardRepository rewards;
    private final RewardRedemptionRepository redemptions;
    private final SettingService settings;
    private final NotificationService notifications;

    public LoyaltyService(LoyaltyAccountRepository accounts, LoyaltyTransactionRepository txs, LoyaltyLevelRepository levels,
                          RewardRepository rewards, RewardRedemptionRepository redemptions, SettingService settings,
                          NotificationService notifications) {
        this.accounts = accounts;
        this.txs = txs;
        this.levels = levels;
        this.rewards = rewards;
        this.redemptions = redemptions;
        this.settings = settings;
        this.notifications = notifications;
    }

    @Transactional
    public LoyaltyAccount ensureAccount(Long userId) {
        return accounts.findByUserId(userId).orElseGet(() -> {
            LoyaltyAccount a = new LoyaltyAccount();
            a.setUserId(userId);
            return accounts.save(a);
        });
    }

    private LoyaltyAccount lock(Long userId) {
        ensureAccount(userId);
        return accounts.findByUserIdForUpdate(userId).orElseThrow();
    }

    /** @return true si les points ont été attribués, false si l'opération avait déjà été créditée ou le plafond est atteint. */
    @Transactional
    public boolean award(Long userId, int points, String reason, String sourceType, String sourceId) {
        if (points <= 0 || userId == null) return false;
        LoyaltyAccount a = lock(userId);
        if (txs.existsBySourceTypeAndSourceIdAndType(sourceType, sourceId, LoyaltyTransactionType.EARN)) return false;
        long today = txs.sumEarnedSince(a.getId(), LocalDate.now().atStartOfDay());
        if (today + points > settings.getInt("loyalty.max-earn-per-day", 300)) return false;
        LoyaltyTransaction t = new LoyaltyTransaction();
        t.setAccountId(a.getId());
        t.setType(LoyaltyTransactionType.EARN);
        t.setPoints(points);
        t.setReason(reason);
        t.setSourceType(sourceType);
        t.setSourceId(sourceId);
        txs.save(t);
        a.setBalance(a.getBalance() + points);
        a.setLifetimePoints(a.getLifetimePoints() + points);
        a.setLevel(levelFor(a.getLifetimePoints()));
        accounts.save(a);
        notifications.notify(userId, NotificationType.LOYALTY, "+" + points + " points de fidélité", reason, "/account/loyalty");
        return true;
    }

    public String levelFor(int lifetime) {
        String name = "BRONZE";
        for (LoyaltyLevel l : levels.findAllByOrderByMinLifetimePointsAsc()) if (lifetime >= l.getMinLifetimePoints()) name = l.getName();
        return name;
    }

    private int levelRank(String name) {
        List<LoyaltyLevel> all = levels.findAllByOrderByMinLifetimePointsAsc();
        for (int i = 0; i < all.size(); i++) if (all.get(i).getName().equals(name)) return i;
        return 0;
    }

    @Transactional
    public RewardRedemption redeem(Long userId, Long rewardId) {
        LoyaltyAccount a = lock(userId);
        Reward r = rewards.findByIdForUpdate(rewardId).orElseThrow(() -> ApiException.notFound("Récompense"));
        if (!Boolean.TRUE.equals(r.getActive())) throw ApiException.conflict("Cette récompense n'est plus disponible.");
        if (r.getStock() <= 0) throw ApiException.conflict("Stock épuisé.");
        if (levelRank(a.getLevel()) < levelRank(r.getMinLevel())) throw ApiException.forbidden("Niveau de fidélité insuffisant (" + r.getMinLevel() + " requis).");
        if (a.getBalance() < r.getCostPoints()) throw ApiException.conflict("Solde de points insuffisant.");
        String code = "OFF-" + TokenUtil.randomToken(6).toUpperCase().replace('-', 'X').replace('_', 'Y');
        LoyaltyTransaction t = new LoyaltyTransaction();
        t.setAccountId(a.getId());
        t.setType(LoyaltyTransactionType.SPEND);
        t.setPoints(-r.getCostPoints());
        t.setReason("Récompense : " + r.getTitle());
        t.setSourceType("REWARD");
        t.setSourceId(code);
        txs.save(t);
        a.setBalance(a.getBalance() - r.getCostPoints());
        accounts.save(a);
        r.setStock(r.getStock() - 1);
        rewards.save(r);
        RewardRedemption rr = new RewardRedemption();
        rr.setUserId(userId);
        rr.setRewardId(r.getId());
        rr.setPointsSpent(r.getCostPoints());
        rr.setStatus(RewardRedemptionStatus.PENDING);
        rr.setCode(code);
        return redemptions.save(rr);
    }

    /** Annulation administrative : rembourse les points une seule fois (source REFUND:<id>) et remet le stock. */
    @Transactional
    public void cancelRedemption(Long redemptionId) {
        RewardRedemption rr = redemptions.findById(redemptionId).orElseThrow(() -> ApiException.notFound("Échange"));
        if (rr.getStatus() != RewardRedemptionStatus.PENDING) throw ApiException.conflict("Seul un échange en attente peut être annulé.");
        LoyaltyAccount a = lock(rr.getUserId());
        String src = "REFUND:" + rr.getId();
        if (txs.existsBySourceTypeAndSourceIdAndType("REFUND", String.valueOf(rr.getId()), LoyaltyTransactionType.ADJUST)) return;
        LoyaltyTransaction t = new LoyaltyTransaction();
        t.setAccountId(a.getId());
        t.setType(LoyaltyTransactionType.ADJUST);
        t.setPoints(rr.getPointsSpent());
        t.setReason("Remboursement : échange annulé " + rr.getCode());
        t.setSourceType("REFUND");
        t.setSourceId(String.valueOf(rr.getId()));
        txs.save(t);
        a.setBalance(a.getBalance() + rr.getPointsSpent());
        accounts.save(a);
        rewards.findByIdForUpdate(rr.getRewardId()).ifPresent(rw -> { rw.setStock(rw.getStock() + 1); rewards.save(rw); });
        rr.setStatus(RewardRedemptionStatus.CANCELLED);
        redemptions.save(rr);
        notifications.notify(rr.getUserId(), NotificationType.LOYALTY, "Échange annulé", "Vos points ont été remboursés.", "/account/loyalty");
    }

    @Transactional
    public void fulfill(Long redemptionId) {
        RewardRedemption rr = redemptions.findById(redemptionId).orElseThrow(() -> ApiException.notFound("Échange"));
        if (rr.getStatus() != RewardRedemptionStatus.PENDING) throw ApiException.conflict("Échange déjà traité.");
        rr.setStatus(RewardRedemptionStatus.FULFILLED);
        rr.setUsedAt(LocalDateTime.now());
        redemptions.save(rr);
        notifications.notify(rr.getUserId(), NotificationType.LOYALTY, "Récompense utilisée", "Votre code " + rr.getCode() + " a été validé.", "/account/rewards");
    }
}
