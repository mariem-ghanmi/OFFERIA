package com.offeria.controller;

import com.offeria.dto.PageResponse;
import com.offeria.entity.*;
import com.offeria.repository.*;
import com.offeria.security.AuthUser;
import com.offeria.service.LoyaltyService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/loyalty")
@Tag(name = "Fidélité et récompenses")
public class LoyaltyController {
    public record LevelDto(String name, int minLifetimePoints) {}
    public record LoyaltyDto(int balance, int lifetimePoints, String level, String nextLevel, Integer pointsToNextLevel, List<LevelDto> levels) {}
    public record TxDto(Long id, String type, int points, String reason, LocalDateTime createdAt) {}
    public record RedemptionDto(Long id, Long rewardId, String rewardTitle, int pointsSpent, String status, String code, LocalDateTime createdAt) {}

    private final LoyaltyService service;
    private final LoyaltyTransactionRepository txs;
    private final LoyaltyLevelRepository levels;
    private final RewardRedemptionRepository redemptions;
    private final RewardRepository rewards;

    public LoyaltyController(LoyaltyService service, LoyaltyTransactionRepository txs, LoyaltyLevelRepository levels,
                             RewardRedemptionRepository redemptions, RewardRepository rewards) {
        this.service = service;
        this.txs = txs;
        this.levels = levels;
        this.redemptions = redemptions;
        this.rewards = rewards;
    }

    @GetMapping
    public LoyaltyDto me(@AuthenticationPrincipal AuthUser u) {
        LoyaltyAccount a = service.ensureAccount(u.id());
        List<LoyaltyLevel> all = levels.findAllByOrderByMinLifetimePointsAsc();
        LoyaltyLevel next = all.stream().filter(l -> l.getMinLifetimePoints() > a.getLifetimePoints()).findFirst().orElse(null);
        return new LoyaltyDto(a.getBalance(), a.getLifetimePoints(), a.getLevel(), next == null ? null : next.getName(),
                next == null ? null : next.getMinLifetimePoints() - a.getLifetimePoints(),
                all.stream().map(l -> new LevelDto(l.getName(), l.getMinLifetimePoints())).toList());
    }

    @GetMapping("/transactions")
    public PageResponse<TxDto> transactions(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size,
                                            @AuthenticationPrincipal AuthUser u) {
        LoyaltyAccount a = service.ensureAccount(u.id());
        var p = txs.findByAccountId(a.getId(), PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by(Sort.Direction.DESC, "createdAt", "id")));
        return PageResponse.of(p, t -> new TxDto(t.getId(), t.getType().name(), t.getPoints(), t.getReason(), t.getCreatedAt()));
    }

    @PostMapping("/rewards/{id}/redeem")
    public RedemptionDto redeem(@PathVariable Long id, @AuthenticationPrincipal AuthUser u) {
        RewardRedemption rr = service.redeem(u.id(), id);
        return dto(rr, rewards.findById(rr.getRewardId()).map(Reward::getTitle).orElse("?"));
    }

    @GetMapping("/redemptions")
    public PageResponse<RedemptionDto> myRedemptions(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size,
                                                     @AuthenticationPrincipal AuthUser u) {
        var p = redemptions.findByUserId(u.id(), PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by(Sort.Direction.DESC, "createdAt", "id")));
        Map<Long, String> titles = rewards.findAllById(p.getContent().stream().map(RewardRedemption::getRewardId).toList()).stream()
                .collect(Collectors.toMap(Reward::getId, Reward::getTitle));
        return PageResponse.of(p, r -> dto(r, titles.getOrDefault(r.getRewardId(), "?")));
    }

    static RedemptionDto dto(RewardRedemption r, String title) {
        return new RedemptionDto(r.getId(), r.getRewardId(), title, r.getPointsSpent(), r.getStatus().name(), r.getCode(), r.getCreatedAt());
    }
}
