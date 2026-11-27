package com.offeria.service;

import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;

/** RGPD : consentements, export, demande de suppression avec délai de grâce, anonymisation. */
@Service
public class PrivacyService {
    private final UserRepository users;
    private final UserProfileRepository profiles;
    private final ConsentRecordRepository consents;
    private final ProductRepository products;
    private final ServiceListingRepository services;
    private final SearchRequestRepository requests;
    private final FavoriteRepository favorites;
    private final ReviewRepository reviews;
    private final ReservationRepository reservations;
    private final NotificationRepository notifications;
    private final MessageRepository messages;
    private final SecurityEventRepository events;
    private final PaymentRepository payments;
    private final LoyaltyAccountRepository loyalty;
    private final ProfessionalProfileRepository pros;
    private final SessionService sessions;
    private final UserService userService;
    private final MailService mail;
    private final int graceDays;

    public PrivacyService(UserRepository users, UserProfileRepository profiles, ConsentRecordRepository consents, ProductRepository products,
                          ServiceListingRepository services, SearchRequestRepository requests, FavoriteRepository favorites, ReviewRepository reviews,
                          ReservationRepository reservations, NotificationRepository notifications, MessageRepository messages, SecurityEventRepository events,
                          PaymentRepository payments, LoyaltyAccountRepository loyalty, ProfessionalProfileRepository pros, SessionService sessions,
                          UserService userService, MailService mail, @Value("${offeria.privacy.deletion-grace-days:14}") int graceDays) {
        this.users = users; this.profiles = profiles; this.consents = consents; this.products = products; this.services = services;
        this.requests = requests; this.favorites = favorites; this.reviews = reviews; this.reservations = reservations; this.notifications = notifications;
        this.messages = messages; this.events = events; this.payments = payments; this.loyalty = loyalty; this.pros = pros; this.sessions = sessions;
        this.userService = userService; this.mail = mail; this.graceDays = graceDays;
    }

    public int graceDays() { return graceDays; }

    @Transactional
    public ConsentRecord setConsent(Long userId, String type, boolean granted, String ip) {
        ConsentRecord c = new ConsentRecord(); // historique conservé : une ligne par décision
        c.setUserId(userId);
        c.setConsentType(type);
        c.setGranted(granted);
        c.setVersion("2026-11");
        c.setIpAddress(ip);
        return consents.save(c);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> export(Long userId) {
        User u = users.findById(userId).orElseThrow(() -> ApiException.notFound("Utilisateur"));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("exportedAt", LocalDateTime.now().toString());
        out.put("account", Map.of("email", u.getEmail(), "firstName", u.getFirstName(), "lastName", u.getLastName(), "phone", String.valueOf(u.getPhone()),
                "status", u.getStatus().name(), "createdAt", String.valueOf(u.getCreatedAt())));
        out.put("profile", userService.profileOf(userId));
        out.put("products", products.findByOwnerId(userId).stream().map(p -> Map.of("id", p.getId(), "title", p.getTitle(), "price", p.getPrice(), "status", p.getStatus().name())).toList());
        out.put("services", services.findByOwnerId(userId).stream().map(s -> Map.of("id", s.getId(), "title", s.getTitle(), "status", s.getStatus().name())).toList());
        out.put("favorites", favorites.findByUserId(userId).stream().map(f -> Map.of("type", f.getTargetType().name(), "id", f.getTargetId())).toList());
        out.put("reviewsWritten", reviews.findByReviewerId(userId).stream().map(r -> Map.of("id", r.getId(), "rating", r.getRating(), "comment", String.valueOf(r.getCommentText()))).toList());
        out.put("messagesSent", messages.findBySenderId(userId).stream().map(m -> Map.of("conversationId", m.getConversationId(), "body", m.getBody(), "at", String.valueOf(m.getCreatedAt()))).toList());
        out.put("securityEvents", events.findByUserId(userId).stream().map(e -> Map.of("type", e.getType(), "at", String.valueOf(e.getCreatedAt()), "ip", String.valueOf(e.getIpAddress()))).toList());
        out.put("payments", payments.findByUserId(userId).stream().map(p -> Map.of("ref", p.getRefCode(), "amount", p.getAmount(), "demo", p.getDemo())).toList());
        out.put("consents", consents.findByUserIdOrderByCreatedAtDesc(userId).stream().map(c -> Map.of("type", c.getConsentType(), "granted", c.getGranted(), "at", String.valueOf(c.getCreatedAt()))).toList());
        return out;
    }

    @Transactional
    public LocalDateTime requestDeletion(Long userId, String reason) {
        User u = users.findById(userId).orElseThrow(() -> ApiException.notFound("Utilisateur"));
        if (u.getDeletionRequestedAt() == null) u.setDeletionRequestedAt(LocalDateTime.now());
        users.save(u);
        sessions.revokeAll(userId, null, "DELETION_REQUESTED");
        mail.send(u.getEmail(), "Demande de suppression de votre compte OFFERIA",
                "Votre compte sera supprimé définitivement le " + u.getDeletionRequestedAt().plusDays(graceDays).toLocalDate()
                        + ". Reconnectez-vous avant cette date pour annuler.", false);
        return u.getDeletionRequestedAt().plusDays(graceDays);
    }

    @Transactional
    public void cancelDeletion(Long userId) {
        users.findById(userId).ifPresent(u -> { u.setDeletionRequestedAt(null); users.save(u); });
    }

    /** Anonymise les données personnelles ; conserve les enregistrements techniques non identifiants (intégrité des avis, ventes, journaux). */
    @Transactional
    public void anonymize(Long userId) {
        User u = users.findById(userId).orElse(null);
        if (u == null || u.getStatus() == UserStatus.DELETED) return;
        u.setEmail("deleted-" + userId + "@deleted.offeria.invalid");
        u.setFirstName("Utilisateur");
        u.setLastName("supprimé");
        u.setPhone(null);
        u.setPasswordHash("!");
        u.setStatus(UserStatus.DELETED);
        u.setEmailVerified(false);
        u.setPhoneVerified(false);
        users.save(u);
        profiles.findByUserId(userId).ifPresent(p -> { p.setBio(null); p.setAddress(null); p.setBirthDate(null); p.setAvatarFileId(null); profiles.save(p); });
        pros.findByUserId(userId).ifPresent(p -> { p.setActive(false); p.setContactPhone(null); p.setContactEmail(null); pros.save(p); });
        products.findByOwnerId(userId).forEach(p -> { if (p.getStatus() == ProductStatus.PUBLISHED) { p.setStatus(ProductStatus.UNPUBLISHED); products.save(p); } });
        services.findByOwnerId(userId).forEach(s -> { if (s.getStatus() == ServiceListingStatus.PUBLISHED) { s.setStatus(ServiceListingStatus.UNPUBLISHED); services.save(s); } });
        favorites.findByUserId(userId).forEach(favorites::delete);
        notifications.findByUserId(userId).forEach(notifications::delete);
        sessions.revokeAll(userId, null, "ACCOUNT_DELETED");
    }

    @Scheduled(cron = "0 15 3 * * *")
    public void purgeDue() {
        for (User u : users.findByDeletionRequestedAtBeforeAndStatusNot(LocalDateTime.now().minusDays(graceDays), UserStatus.DELETED)) anonymize(u.getId());
    }
}
