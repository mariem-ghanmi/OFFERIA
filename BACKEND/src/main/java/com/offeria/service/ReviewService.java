package com.offeria.service;

import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Avis vérifiés : un avis n'existe que s'il est rattaché à une opération réellement terminée dont l'auteur est le client
 * (réservation TERMINÉE, vente enregistrée à son nom, proposition ACCEPTÉE à sa demande). Une seule évaluation par
 * utilisateur et opération (contrainte unique en base + vérification préalable).
 */
@Service
public class ReviewService {
    private final ReviewRepository reviews;
    private final ReservationRepository reservations;
    private final SaleRepository sales;
    private final OfferRepository offers;
    private final SearchRequestRepository requests;
    private final ProfessionalProfileRepository profiles;
    private final ServiceListingRepository services;
    private final ProductRepository products;
    private final NotificationService notifications;
    private final LoyaltyService loyalty;
    private final SettingService settings;

    public ReviewService(ReviewRepository reviews, ReservationRepository reservations, SaleRepository sales, OfferRepository offers,
                         SearchRequestRepository requests, ProfessionalProfileRepository profiles, ServiceListingRepository services,
                         ProductRepository products, NotificationService notifications, LoyaltyService loyalty, SettingService settings) {
        this.reviews = reviews;
        this.reservations = reservations;
        this.sales = sales;
        this.offers = offers;
        this.requests = requests;
        this.profiles = profiles;
        this.services = services;
        this.products = products;
        this.notifications = notifications;
        this.loyalty = loyalty;
        this.settings = settings;
    }

    @Transactional
    public Review create(Long userId, ReviewOperationType type, Long operationId, int rating, String comment) {
        if (rating < 1 || rating > 5) throw ApiException.badRequest("La note doit être comprise entre 1 et 5.");
        if (reviews.existsByReviewerIdAndOperationTypeAndOperationId(userId, type, operationId)) throw ApiException.conflict("Vous avez déjà évalué cette opération.");
        Long profileId; Long serviceId = null; Long productId = null;
        switch (type) {
            case RESERVATION -> {
                Reservation r = reservations.findById(operationId).filter(x -> x.getClientId().equals(userId)).orElseThrow(() -> ApiException.notFound("Opération"));
                if (r.getStatus() != ReservationStatus.COMPLETED) throw ApiException.conflict("La prestation n'est pas terminée.");
                profileId = r.getProfileId();
                serviceId = r.getServiceId();
            }
            case SALE -> {
                Sale s = sales.findById(operationId).filter(x -> userId.equals(x.getBuyerUserId())).orElseThrow(() -> ApiException.notFound("Opération"));
                profileId = s.getProfileId();
                productId = s.getProductId();
                serviceId = s.getServiceId();
            }
            case OFFER -> {
                Offer o = offers.findById(operationId).orElseThrow(() -> ApiException.notFound("Opération"));
                SearchRequest rq = requests.findById(o.getRequestId()).orElseThrow(() -> ApiException.notFound("Opération"));
                if (!rq.getOwnerId().equals(userId) || o.getStatus() != OfferStatus.ACCEPTED) throw ApiException.notFound("Opération");
                profileId = profiles.findByUserId(o.getSenderId()).map(ProfessionalProfile::getId)
                        .orElseThrow(() -> ApiException.conflict("L'auteur de la proposition n'a pas de profil professionnel à évaluer."));
            }
            default -> throw ApiException.badRequest("Ce type d'opération n'est pas encore pris en charge pour les avis.");
        }
        ProfessionalProfile p = profiles.findById(profileId).orElseThrow(() -> ApiException.notFound("Profil"));
        if (p.getUserId().equals(userId)) throw ApiException.badRequest("Vous ne pouvez pas vous évaluer vous-même.");
        Review r = new Review();
        r.setReviewerId(userId);
        r.setProfileId(profileId);
        r.setServiceId(serviceId);
        r.setProductId(productId);
        r.setOperationType(type);
        r.setOperationId(operationId);
        r.setRating(rating);
        r.setCommentText(comment);
        r.setStatus(ReviewStatus.PUBLISHED);
        r.setVerified(true);
        r = reviews.save(r);
        recompute(r);
        notifications.notify(p.getUserId(), NotificationType.REVIEW_RECEIVED, "Nouvel avis (" + rating + "/5)", comment, "/pro/reviews");
        loyalty.award(userId, settings.getInt("loyalty.points.review-posted", 10), "Avis publié", "REVIEW", String.valueOf(r.getId()));
        return r;
    }

    @Transactional
    public Review update(Long userId, Long id, int rating, String comment) {
        Review r = reviews.findById(id).filter(x -> x.getReviewerId().equals(userId)).orElseThrow(() -> ApiException.notFound("Avis"));
        int days = settings.getInt("review.edit-window-days", 7);
        if (r.getCreatedAt().plusDays(days).isBefore(LocalDateTime.now())) throw ApiException.conflict("La période de modification (" + days + " jours) est terminée.");
        if (r.getStatus() != ReviewStatus.PUBLISHED) throw ApiException.conflict("Cet avis n'est plus modifiable.");
        if (rating < 1 || rating > 5) throw ApiException.badRequest("La note doit être comprise entre 1 et 5.");
        r.setRating(rating);
        r.setCommentText(comment);
        r = reviews.save(r);
        recompute(r);
        return r;
    }

    @Transactional
    public void remove(Long userId, boolean admin, Long id) {
        Review r = reviews.findById(id).filter(x -> admin || x.getReviewerId().equals(userId)).orElseThrow(() -> ApiException.notFound("Avis"));
        r.setStatus(ReviewStatus.REMOVED);
        reviews.save(r);
        recompute(r);
    }

    @Transactional
    public Review setStatus(Long id, ReviewStatus status) {
        Review r = reviews.findById(id).orElseThrow(() -> ApiException.notFound("Avis"));
        r.setStatus(status);
        r = reviews.save(r);
        recompute(r);
        return r;
    }

    @Transactional
    public Review reply(Long userId, Long id, String reply) {
        Review r = reviews.findById(id).orElseThrow(() -> ApiException.notFound("Avis"));
        ProfessionalProfile p = profiles.findById(r.getProfileId()).orElseThrow(() -> ApiException.notFound("Profil"));
        if (!p.getUserId().equals(userId)) throw ApiException.notFound("Avis");
        r.setProReply(reply);
        r.setProRepliedAt(LocalDateTime.now());
        return reviews.save(r);
    }

    /** Recalcule les moyennes à partir des avis PUBLIÉS uniquement. */
    private void recompute(Review r) {
        profiles.findById(r.getProfileId()).ifPresent(p -> {
            p.setRatingAvg(scale(reviews.avgByProfile(p.getId())));
            p.setRatingCount((int) reviews.countByProfileIdAndStatus(p.getId(), ReviewStatus.PUBLISHED));
            profiles.save(p);
        });
        if (r.getServiceId() != null) services.findById(r.getServiceId()).ifPresent(s -> {
            s.setRatingAvg(scale(reviews.avgByService(s.getId())));
            s.setRatingCount((int) reviews.countByServiceIdAndStatus(s.getId(), ReviewStatus.PUBLISHED));
            services.save(s);
        });
        if (r.getProductId() != null) products.findById(r.getProductId()).ifPresent(p -> {
            p.setRatingAvg(scale(reviews.avgByProduct(p.getId())));
            p.setRatingCount((int) reviews.countByProductIdAndStatus(p.getId(), ReviewStatus.PUBLISHED));
            products.save(p);
        });
    }

    private static BigDecimal scale(Double d) { return BigDecimal.valueOf(d == null ? 0 : d).setScale(2, RoundingMode.HALF_UP); }
}
