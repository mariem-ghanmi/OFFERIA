package com.offeria.controller;

import com.offeria.enums.*;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import com.offeria.security.AuthUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityManager;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.*;

/** Statistiques calculées à la demande (aucune table dédiée : les chiffres ne peuvent pas diverger des données). */
@RestController
@Tag(name = "Statistiques")
public class StatsController {
    private final ProductRepository products;
    private final ServiceListingRepository services;
    private final FavoriteRepository favorites;
    private final ProfessionalProfileRepository pros;
    private final ProfessionalProjectRepository projects;
    private final ProClientRepository clients;
    private final NotificationRepository notifications;
    private final EntityManager em;

    public StatsController(ProductRepository products, ServiceListingRepository services, FavoriteRepository favorites, ProfessionalProfileRepository pros,
                           ProfessionalProjectRepository projects, ProClientRepository clients, NotificationRepository notifications, EntityManager em) {
        this.products = products; this.services = services; this.favorites = favorites; this.pros = pros; this.projects = projects;
        this.clients = clients; this.notifications = notifications; this.em = em;
    }

    private long count(String jpql, Object... kv) {
        var q = em.createQuery(jpql, Long.class);
        for (int i = 0; i < kv.length; i += 2) q.setParameter((String) kv[i], kv[i + 1]);
        return q.getSingleResult();
    }

    @GetMapping("/api/me/dashboard")
    public Map<String, Object> me(@AuthenticationPrincipal AuthUser u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("products", products.countByOwnerId(u.id()));
        m.put("services", services.countByOwnerId(u.id()));
        m.put("requests", count("select count(r) from SearchRequest r where r.ownerId = :u", "u", u.id()));
        m.put("offersSent", count("select count(o) from Offer o where o.senderId = :u", "u", u.id()));
        m.put("offersReceived", count("select count(o) from Offer o where o.requestId in (select r.id from SearchRequest r where r.ownerId = :u)", "u", u.id()));
        m.put("reservations", count("select count(r) from Reservation r where r.clientId = :u", "u", u.id()));
        m.put("favorites", favorites.countByUserId(u.id()));
        m.put("unreadNotifications", notifications.countByUserIdAndReadAtIsNull(u.id()));
        m.put("unreadMessages", count("select count(m) from Message m where m.readAt is null and m.hidden = false and m.senderId <> :u and m.conversationId in "
                + "(select c.id from Conversation c where c.participantA = :u or c.participantB = :u)", "u", u.id()));
        var acc = em.createQuery("select a from LoyaltyAccount a where a.userId = :u", com.offeria.entity.LoyaltyAccount.class).setParameter("u", u.id()).getResultList();
        m.put("loyaltyBalance", acc.isEmpty() ? 0 : acc.get(0).getBalance());
        m.put("loyaltyLevel", acc.isEmpty() ? "BRONZE" : acc.get(0).getLevel());
        return m;
    }

    @GetMapping("/api/pro/me/stats")
    public Map<String, Object> pro(@AuthenticationPrincipal AuthUser u) {
        var p = pros.findByUserId(u.id()).orElseThrow(() -> ApiException.notFound("Profil professionnel"));
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("profileViews", p.getViewCount());
        m.put("ratingAvg", p.getRatingAvg());
        m.put("ratingCount", p.getRatingCount());
        m.put("services", services.countByOwnerId(u.id()));
        m.put("products", products.countByOwnerId(u.id()));
        m.put("projects", projects.findByProfileId(p.getId()).size());
        m.put("clients", clients.countByProfileId(p.getId()));
        for (ReservationStatus s : ReservationStatus.values())
            m.put("reservations" + s.name().charAt(0) + s.name().substring(1).toLowerCase(Locale.ROOT),
                    count("select count(r) from Reservation r where r.profileId = :p and r.status = :s", "p", p.getId(), "s", s));
        m.put("topProjects", projects.findTop5ByProfileIdOrderByViewCountDesc(p.getId()).stream().map(x -> Map.of("id", x.getId(), "title", x.getTitle(), "views", x.getViewCount())).toList());
        return m;
    }
}
