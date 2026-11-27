package com.offeria.service.hook;

import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import com.offeria.security.AuthUser;
import com.offeria.service.CrudHook;
import com.offeria.service.SettingService;
import com.offeria.service.SuspiciousActivityService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.LocalDateTime;

/** Règles de publication : e-mail vérifié obligatoire, détection de rafales de publication, ligne de stock automatique. */
@Configuration
public class ListingHooks {
    private final UserRepository users;
    private final InventoryRepository inventories;
    private final ProductRepository products;
    private final ServiceListingRepository services;
    private final SettingService settings;
    private final SuspiciousActivityService suspicious;

    public ListingHooks(UserRepository users, InventoryRepository inventories, ProductRepository products, ServiceListingRepository services,
                        SettingService settings, SuspiciousActivityService suspicious) {
        this.users = users;
        this.inventories = inventories;
        this.products = products;
        this.services = services;
        this.settings = settings;
        this.suspicious = suspicious;
    }

    private void requireVerifiedEmail(Long userId) {
        if (!users.findById(userId).map(User::isEmailVerified).orElse(false))
            throw new ApiException(org.springframework.http.HttpStatus.FORBIDDEN, "EMAIL_NOT_VERIFIED", "Vérifiez votre adresse e-mail avant de publier.");
    }

    private void burst(Long userId, long recent) {
        if (recent >= settings.getInt("security.listing-burst", 10)) suspicious.flag(userId, "LISTING_BURST", recent + " annonces créées en 1 heure", 2);
    }

    @Bean
    public CrudHook<Product> productHook() {
        return new CrudHook<>() {
            @Override public void beforeCreate(Product p, AuthUser u) {
                if (p.getStatus() == ProductStatus.PUBLISHED) requireVerifiedEmail(u.id());
                burst(u.id(), products.countByOwnerIdAndCreatedAtAfter(u.id(), LocalDateTime.now().minusHours(1)));
            }
            @Override public void afterCreate(Product p, AuthUser u) {
                Inventory i = new Inventory();
                i.setProductId(p.getId());
                i.setQuantity(p.getQuantity() == null ? 0 : p.getQuantity());
                inventories.save(i);
            }
            @Override public void onStatusChange(Product p, String o, String n, AuthUser u) {
                if ("PUBLISHED".equals(n)) requireVerifiedEmail(p.getOwnerId());
            }
        };
    }

    @Bean
    public CrudHook<ServiceListing> serviceHook() {
        return new CrudHook<>() {
            @Override public void beforeCreate(ServiceListing s, AuthUser u) {
                if (s.getStatus() == ServiceListingStatus.PUBLISHED) requireVerifiedEmail(u.id());
                burst(u.id(), services.countByOwnerIdAndCreatedAtAfter(u.id(), LocalDateTime.now().minusHours(1)));
            }
            @Override public void onStatusChange(ServiceListing s, String o, String n, AuthUser u) {
                if ("PUBLISHED".equals(n)) requireVerifiedEmail(s.getOwnerId());
            }
        };
    }
}
