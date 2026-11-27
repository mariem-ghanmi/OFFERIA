package com.offeria.service;

import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Demandes de devis sur un service : PENDING → QUOTED → ACCEPTED/DECLINED ; CLOSED par le prestataire. */
@Service
public class QuoteService {
    private final QuoteRequestRepository quotes;
    private final ServiceListingRepository services;
    private final NotificationService notifications;

    public QuoteService(QuoteRequestRepository quotes, ServiceListingRepository services, NotificationService notifications) {
        this.quotes = quotes;
        this.services = services;
        this.notifications = notifications;
    }

    @Transactional
    public QuoteRequest create(Long userId, Long serviceId, String message, LocalDate desiredDate) {
        ServiceListing s = services.findById(serviceId).orElseThrow(() -> ApiException.notFound("Service"));
        if (s.getStatus() != ServiceListingStatus.PUBLISHED) throw ApiException.conflict("Ce service n'est pas disponible.");
        if (s.getOwnerId().equals(userId)) throw ApiException.badRequest("Vous ne pouvez pas demander un devis pour votre propre service.");
        if (desiredDate != null && desiredDate.isBefore(LocalDate.now())) throw ApiException.badRequest("La date souhaitée est passée.");
        QuoteRequest q = new QuoteRequest();
        q.setServiceId(serviceId);
        q.setRequesterId(userId);
        q.setProviderUserId(s.getOwnerId());
        q.setMessage(message);
        q.setDesiredDate(desiredDate);
        q.setStatus(QuoteRequestStatus.PENDING);
        q = quotes.save(q);
        notifications.notify(s.getOwnerId(), NotificationType.QUOTE, "Nouvelle demande de devis", s.getTitle(), "/pro/quotes");
        return q;
    }

    @Transactional
    public QuoteRequest respond(Long userId, Long id, BigDecimal price, String response) {
        QuoteRequest q = quotes.findById(id).filter(x -> x.getProviderUserId().equals(userId)).orElseThrow(() -> ApiException.notFound("Devis"));
        if (q.getStatus() != QuoteRequestStatus.PENDING) throw ApiException.conflict("Ce devis a déjà reçu une réponse.");
        if (price == null || price.signum() < 0) throw ApiException.badRequest("Prix invalide.");
        q.setQuotedPrice(price);
        q.setResponse(response);
        q.setStatus(QuoteRequestStatus.QUOTED);
        notifications.notify(q.getRequesterId(), NotificationType.QUOTE, "Vous avez reçu un devis", price + " TND", "/account/quotes");
        return quotes.save(q);
    }

    @Transactional
    public QuoteRequest decide(Long userId, Long id, boolean accept) {
        QuoteRequest q = quotes.findById(id).filter(x -> x.getRequesterId().equals(userId)).orElseThrow(() -> ApiException.notFound("Devis"));
        if (q.getStatus() != QuoteRequestStatus.QUOTED) throw ApiException.conflict("Aucun devis à accepter ou refuser.");
        q.setStatus(accept ? QuoteRequestStatus.ACCEPTED : QuoteRequestStatus.DECLINED);
        notifications.notify(q.getProviderUserId(), NotificationType.QUOTE, accept ? "Devis accepté" : "Devis refusé", null, "/pro/quotes");
        return quotes.save(q);
    }

    @Transactional
    public QuoteRequest close(Long userId, Long id) {
        QuoteRequest q = quotes.findById(id).filter(x -> x.getProviderUserId().equals(userId) || x.getRequesterId().equals(userId))
                .orElseThrow(() -> ApiException.notFound("Devis"));
        if (q.getStatus() == QuoteRequestStatus.CLOSED) throw ApiException.conflict("Déjà clôturé.");
        q.setStatus(QuoteRequestStatus.CLOSED);
        return quotes.save(q);
    }
}
