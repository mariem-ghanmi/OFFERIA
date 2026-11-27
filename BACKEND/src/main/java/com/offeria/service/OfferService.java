package com.offeria.service;

import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Offres/propositions en réponse à une demande « Je cherche… » : transitions de statut strictes. */
@Service
public class OfferService {
    public record OfferInput(Long requestId, BigDecimal price, String description, Integer estimatedDurationDays, String availability,
                             String conditions, LocalDate validUntil, Long attachmentFileId) {}

    private final OfferRepository offers;
    private final SearchRequestRepository requests;
    private final FileAssetRepository files;
    private final NotificationService notifications;

    public OfferService(OfferRepository offers, SearchRequestRepository requests, FileAssetRepository files, NotificationService notifications) {
        this.offers = offers;
        this.requests = requests;
        this.files = files;
        this.notifications = notifications;
    }

    @Transactional
    public Offer create(Long userId, OfferInput in) {
        SearchRequest r = requests.findById(in.requestId()).orElseThrow(() -> ApiException.notFound("Demande"));
        if (r.getStatus() != SearchRequestStatus.OPEN) throw ApiException.conflict("Cette demande n'accepte plus de propositions.");
        if (r.getExpiresAt() != null && r.getExpiresAt().isBefore(java.time.LocalDateTime.now())) throw ApiException.conflict("Cette demande a expiré.");
        if (r.getOwnerId().equals(userId)) throw ApiException.badRequest("Vous ne pouvez pas répondre à votre propre demande.");
        if (offers.existsByRequestIdAndSenderIdAndStatus(r.getId(), userId, OfferStatus.PENDING))
            throw ApiException.conflict("Vous avez déjà une proposition en attente pour cette demande.");
        if (in.price() == null || in.price().signum() < 0) throw ApiException.badRequest("Prix invalide.");
        if (in.validUntil() != null && in.validUntil().isBefore(LocalDate.now())) throw ApiException.badRequest("La date de validité est passée.");
        if (in.attachmentFileId() != null && !files.findById(in.attachmentFileId()).map(f -> userId.equals(f.getOwnerId())).orElse(false))
            throw ApiException.forbidden("Pièce jointe non autorisée.");
        Offer o = new Offer();
        o.setRequestId(r.getId());
        o.setSenderId(userId);
        o.setPrice(in.price());
        o.setDescription(in.description());
        o.setEstimatedDurationDays(in.estimatedDurationDays());
        o.setAvailability(in.availability());
        o.setConditions(in.conditions());
        o.setValidUntil(in.validUntil());
        o.setAttachmentFileId(in.attachmentFileId());
        o.setStatus(OfferStatus.PENDING);
        o = offers.save(o);
        notifications.notify(r.getOwnerId(), NotificationType.OFFER_NEW, "Nouvelle proposition", "Pour votre demande « " + r.getTitle() + " »", "/requests/" + r.getId());
        return o;
    }

    @Transactional
    public Offer accept(Long userId, Long offerId) {
        Offer o = offers.findById(offerId).orElseThrow(() -> ApiException.notFound("Proposition"));
        SearchRequest r = requests.findByIdForUpdate(o.getRequestId()).orElseThrow(() -> ApiException.notFound("Demande"));
        if (!r.getOwnerId().equals(userId)) throw ApiException.notFound("Proposition");
        o = offers.findById(offerId).orElseThrow();
        if (o.getStatus() != OfferStatus.PENDING) throw ApiException.conflict("Cette proposition n'est plus en attente.");
        if (r.getStatus() != SearchRequestStatus.OPEN) throw ApiException.conflict("La demande est déjà clôturée.");
        if (o.getValidUntil() != null && o.getValidUntil().isBefore(LocalDate.now())) throw ApiException.conflict("Cette proposition a expiré.");
        o.setStatus(OfferStatus.ACCEPTED);
        offers.save(o);
        for (Offer other : offers.findByRequestIdAndStatus(r.getId(), OfferStatus.PENDING)) {
            if (!other.getId().equals(o.getId())) {
                other.setStatus(OfferStatus.REJECTED);
                offers.save(other);
                notifications.notify(other.getSenderId(), NotificationType.OFFER_DECISION, "Proposition non retenue", "Demande : " + r.getTitle(), "/account/offers");
            }
        }
        r.setStatus(SearchRequestStatus.CLOSED);
        requests.save(r);
        notifications.notify(o.getSenderId(), NotificationType.OFFER_DECISION, "Proposition acceptée !", "Demande : " + r.getTitle(), "/account/offers");
        return o;
    }

    @Transactional
    public Offer reject(Long userId, Long offerId) {
        Offer o = offers.findById(offerId).orElseThrow(() -> ApiException.notFound("Proposition"));
        SearchRequest r = requests.findById(o.getRequestId()).orElseThrow(() -> ApiException.notFound("Demande"));
        if (!r.getOwnerId().equals(userId)) throw ApiException.notFound("Proposition");
        if (o.getStatus() != OfferStatus.PENDING) throw ApiException.conflict("Cette proposition n'est plus en attente.");
        o.setStatus(OfferStatus.REJECTED);
        notifications.notify(o.getSenderId(), NotificationType.OFFER_DECISION, "Proposition refusée", "Demande : " + r.getTitle(), "/account/offers");
        return offers.save(o);
    }

    @Transactional
    public Offer withdraw(Long userId, Long offerId) {
        Offer o = offers.findById(offerId).filter(x -> x.getSenderId().equals(userId)).orElseThrow(() -> ApiException.notFound("Proposition"));
        if (o.getStatus() != OfferStatus.PENDING) throw ApiException.conflict("Seule une proposition en attente peut être retirée.");
        o.setStatus(OfferStatus.WITHDRAWN);
        return offers.save(o);
    }

    public List<Offer> visibleForRequest(Long userId, boolean admin, Long requestId) {
        SearchRequest r = requests.findById(requestId).orElseThrow(() -> ApiException.notFound("Demande"));
        if (admin || r.getOwnerId().equals(userId)) return offers.findByRequestId(requestId);
        return offers.findByRequestId(requestId).stream().filter(o -> o.getSenderId().equals(userId)).toList();
    }
}
