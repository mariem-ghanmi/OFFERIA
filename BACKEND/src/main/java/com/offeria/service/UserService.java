package com.offeria.service;

import com.offeria.dto.auth.AuthDtos.*;
import com.offeria.entity.*;
import com.offeria.enums.UserProfileProfileVisibility;
import com.offeria.repository.*;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

/** Construction des DTO utilisateur (privé = moi-même ; public = carte d'identité respectant la confidentialité). */
@Service
public class UserService {
    private final UserRepository users;
    private final UserProfileRepository profiles;
    private final ProfessionalProfileRepository pros;
    private final TwoFactorConfigurationRepository twoFactor;
    private final LoyaltyAccountRepository loyalty;

    public UserService(UserRepository users, UserProfileRepository profiles, ProfessionalProfileRepository pros,
                       TwoFactorConfigurationRepository twoFactor, LoyaltyAccountRepository loyalty) {
        this.users = users;
        this.profiles = profiles;
        this.pros = pros;
        this.twoFactor = twoFactor;
        this.loyalty = loyalty;
    }

    public UserDto toDto(User u) {
        UserProfile p = profiles.findByUserId(u.getId()).orElse(null);
        ProfessionalProfile pro = pros.findByUserId(u.getId()).orElse(null);
        boolean tf = twoFactor.findByUserId(u.getId()).map(c -> Boolean.TRUE.equals(c.getEnabled())).orElse(false);
        LoyaltyAccount acc = loyalty.findByUserId(u.getId()).orElse(null);
        return new UserDto(u.getId(), u.getEmail(), u.getFirstName(), u.getLastName(), u.getPhone(),
                u.getRoles().stream().map(Role::getName).sorted().toList(), u.getStatus().name(), u.isEmailVerified(),
                u.isPhoneVerified(), u.isProfessionalVerified(), tf, pro == null ? null : pro.getId(),
                pro == null ? null : pro.getSlug(), acc == null ? "BRONZE" : acc.getLevel(), acc == null ? 0 : acc.getBalance(),
                p == null ? "fr" : p.getLocale(), p == null ? null : p.getAvatarFileId());
    }

    public MeProfileDto profileOf(Long userId) {
        UserProfile p = profiles.findByUserId(userId).orElseGet(() -> {
            UserProfile n = new UserProfile();
            n.setUserId(userId);
            return profiles.save(n);
        });
        return new MeProfileDto(userId, p.getBio(), p.getAddress(), p.getGovernorateId(), p.getCityId(), p.getBirthDate(),
                Boolean.TRUE.equals(p.getShowPhone()), Boolean.TRUE.equals(p.getShowEmail()),
                p.getProfileVisibility().name(), p.getLocale(), p.getAvatarFileId());
    }

    /** Cartes publiques : respect de la visibilité du profil et des choix d'affichage des coordonnées. */
    public List<PublicUser> publicCards(Collection<Long> ids, boolean authenticated) {
        if (ids.isEmpty()) return List.of();
        Map<Long, UserProfile> prof = profiles.findByUserIdIn(ids).stream().collect(Collectors.toMap(UserProfile::getUserId, x -> x));
        Map<Long, ProfessionalProfile> pro = pros.findByUserIdIn(ids).stream().collect(Collectors.toMap(ProfessionalProfile::getUserId, x -> x));
        List<PublicUser> out = new ArrayList<>();
        for (User u : users.findByIdIn(ids)) {
            UserProfile p = prof.get(u.getId());
            ProfessionalProfile pp = pro.get(u.getId());
            UserProfileProfileVisibility vis = p == null ? UserProfileProfileVisibility.PUBLIC : p.getProfileVisibility();
            boolean visible = vis == UserProfileProfileVisibility.PUBLIC || (vis == UserProfileProfileVisibility.REGISTERED && authenticated);
            boolean deleted = u.getStatus() == com.offeria.enums.UserStatus.DELETED;
            String name;
            if (deleted) name = "Utilisateur supprimé";
            else if (pp != null && Boolean.TRUE.equals(pp.getActive())) name = pp.getDisplayName();
            else if (visible) name = u.getFirstName() + " " + (u.getLastName().isEmpty() ? "" : u.getLastName().charAt(0) + ".");
            else name = "Utilisateur OFFERIA";
            boolean showPhone = visible && !deleted && p != null && Boolean.TRUE.equals(p.getShowPhone());
            boolean showEmail = visible && !deleted && p != null && Boolean.TRUE.equals(p.getShowEmail());
            out.add(new PublicUser(u.getId(), name.trim(), visible && !deleted && p != null ? p.getAvatarFileId() : null,
                    u.isProfessionalVerified() && pp != null && Boolean.TRUE.equals(pp.getVerified()),
                    pp != null && Boolean.TRUE.equals(pp.getActive()) ? pp.getId() : null,
                    pp != null && Boolean.TRUE.equals(pp.getActive()) ? pp.getSlug() : null,
                    showPhone ? u.getPhone() : null, showEmail ? u.getEmail() : null));
        }
        return out;
    }

    public Map<Long, String> displayNames(Collection<Long> ids) {
        return publicCards(ids, true).stream().collect(Collectors.toMap(PublicUser::id, PublicUser::displayName));
    }
}
