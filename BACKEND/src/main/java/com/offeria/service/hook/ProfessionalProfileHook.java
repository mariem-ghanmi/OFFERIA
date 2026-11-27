package com.offeria.service.hook;

import com.offeria.entity.*;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import com.offeria.security.AuthUser;
import com.offeria.service.CrudHook;
import com.offeria.util.TokenUtil;
import org.springframework.stereotype.Component;
import java.text.Normalizer;
import java.util.Locale;

/** Un seul profil pro par utilisateur, slug public unique, QR créé automatiquement, badge pro aligné sur le compte. */
@Component
public class ProfessionalProfileHook implements CrudHook<ProfessionalProfile> {
    private final ProfessionalProfileRepository profiles;
    private final ProfessionalQrCodeRepository qrs;
    private final UserRepository users;

    public ProfessionalProfileHook(ProfessionalProfileRepository profiles, ProfessionalQrCodeRepository qrs, UserRepository users) {
        this.profiles = profiles;
        this.qrs = qrs;
        this.users = users;
    }

    @Override
    public void beforeCreate(ProfessionalProfile p, AuthUser user) {
        Long owner = p.getUserId() == null ? user.id() : p.getUserId();
        p.setUserId(owner);
        if (profiles.findByUserId(owner).isPresent()) throw ApiException.conflict("Vous possédez déjà un profil professionnel.");
        p.setSlug(uniqueSlug(p.getDisplayName()));
        p.setVerified(users.findById(owner).map(User::isProfessionalVerified).orElse(false));
    }

    @Override
    public void afterCreate(ProfessionalProfile p, AuthUser user) {
        ProfessionalQrCode q = new ProfessionalQrCode();
        q.setProfileId(p.getId());
        q.setToken(TokenUtil.randomToken(24));
        q.setActive(true);
        qrs.save(q);
    }

    @Override
    public void beforeUpdate(ProfessionalProfile p, AuthUser user) {
        // le badge « vérifié » n'est modifiable que par la vérification admin, jamais par le propriétaire
        p.setVerified(users.findById(p.getUserId()).map(User::isProfessionalVerified).orElse(false));
    }

    String uniqueSlug(String name) {
        String base = Normalizer.normalize(name == null ? "pro" : name, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
        if (base.isEmpty()) base = "pro";
        if (base.length() > 50) base = base.substring(0, 50);
        String s = base;
        int i = 1;
        while (profiles.existsBySlug(s)) s = base + "-" + (++i);
        return s;
    }
}
