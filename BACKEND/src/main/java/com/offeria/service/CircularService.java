package com.offeria.service;

import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Économie circulaire : propositions d'échange et demandes de récupération de dons. */
@Service
public class CircularService {
    private final ExchangeOfferRepository exchanges;
    private final ExchangeProposalRepository proposals;
    private final DonationRepository donations;
    private final DonationRequestRepository donationRequests;
    private final ProductRepository products;
    private final NotificationService notifications;

    public CircularService(ExchangeOfferRepository exchanges, ExchangeProposalRepository proposals, DonationRepository donations,
                           DonationRequestRepository donationRequests, ProductRepository products, NotificationService notifications) {
        this.exchanges = exchanges;
        this.proposals = proposals;
        this.donations = donations;
        this.donationRequests = donationRequests;
        this.products = products;
        this.notifications = notifications;
    }

    // ---------------- échanges
    @Transactional
    public ExchangeProposal propose(Long userId, Long exchangeId, Long productId, String message) {
        ExchangeOffer ex = exchanges.findById(exchangeId).orElseThrow(() -> ApiException.notFound("Échange"));
        if (ex.getStatus() != ExchangeOfferStatus.OPEN) throw ApiException.conflict("Cet échange n'accepte plus de propositions.");
        if (ex.getOwnerId().equals(userId)) throw ApiException.badRequest("Vous ne pouvez pas répondre à votre propre échange.");
        Product p = products.findById(productId).filter(x -> x.getOwnerId().equals(userId)).orElseThrow(() -> ApiException.badRequest("Choisissez l'un de vos produits."));
        if (proposals.existsByExchangeIdAndProposerIdAndStatus(exchangeId, userId, ExchangeProposalStatus.PENDING))
            throw ApiException.conflict("Vous avez déjà une proposition en attente.");
        ExchangeProposal pr = new ExchangeProposal();
        pr.setExchangeId(exchangeId);
        pr.setProposerId(userId);
        pr.setProposedProductId(p.getId());
        pr.setMessage(message);
        pr.setStatus(ExchangeProposalStatus.PENDING);
        pr = proposals.save(pr);
        notifications.notify(ex.getOwnerId(), NotificationType.EXCHANGE, "Nouvelle proposition d'échange", ex.getTitle(), "/account/exchanges");
        return pr;
    }

    @Transactional
    public ExchangeProposal decideProposal(Long userId, Long proposalId, boolean accept) {
        ExchangeProposal pr = proposals.findById(proposalId).orElseThrow(() -> ApiException.notFound("Proposition"));
        ExchangeOffer ex = exchanges.findByIdForUpdate(pr.getExchangeId()).orElseThrow(() -> ApiException.notFound("Échange"));
        if (!ex.getOwnerId().equals(userId)) throw ApiException.notFound("Proposition");
        pr = proposals.findById(proposalId).orElseThrow();
        if (pr.getStatus() != ExchangeProposalStatus.PENDING) throw ApiException.conflict("Proposition déjà traitée.");
        if (accept) {
            if (ex.getStatus() != ExchangeOfferStatus.OPEN) throw ApiException.conflict("Cet échange n'est plus ouvert.");
            pr.setStatus(ExchangeProposalStatus.ACCEPTED);
            for (ExchangeProposal o : proposals.findByExchangeId(ex.getId())) {
                if (!o.getId().equals(pr.getId()) && o.getStatus() == ExchangeProposalStatus.PENDING) {
                    o.setStatus(ExchangeProposalStatus.REJECTED);
                    proposals.save(o);
                    notifications.notify(o.getProposerId(), NotificationType.EXCHANGE, "Proposition d'échange non retenue", ex.getTitle(), "/account/exchanges");
                }
            }
            ex.setStatus(ExchangeOfferStatus.ACCEPTED);
            exchanges.save(ex);
        } else {
            pr.setStatus(ExchangeProposalStatus.REJECTED);
        }
        notifications.notify(pr.getProposerId(), NotificationType.EXCHANGE, accept ? "Échange accepté" : "Échange refusé", ex.getTitle(), "/account/exchanges");
        return proposals.save(pr);
    }

    @Transactional
    public ExchangeProposal withdrawProposal(Long userId, Long proposalId) {
        ExchangeProposal pr = proposals.findById(proposalId).filter(x -> x.getProposerId().equals(userId)).orElseThrow(() -> ApiException.notFound("Proposition"));
        if (pr.getStatus() != ExchangeProposalStatus.PENDING) throw ApiException.conflict("Seule une proposition en attente peut être retirée.");
        pr.setStatus(ExchangeProposalStatus.WITHDRAWN);
        return proposals.save(pr);
    }

    // ---------------- dons
    @Transactional
    public DonationRequest requestDonation(Long userId, Long donationId, String message) {
        Donation d = donations.findById(donationId).orElseThrow(() -> ApiException.notFound("Don"));
        if (d.getStatus() != DonationStatus.AVAILABLE) throw ApiException.conflict("Ce don n'est plus disponible.");
        if (d.getOwnerId().equals(userId)) throw ApiException.badRequest("Vous ne pouvez pas demander votre propre don.");
        if (d.getAvailableUntil() != null && d.getAvailableUntil().isBefore(java.time.LocalDate.now())) throw ApiException.conflict("Ce don n'est plus disponible.");
        if (donationRequests.existsByDonationIdAndRequesterIdAndStatus(donationId, userId, DonationRequestStatus.PENDING))
            throw ApiException.conflict("Vous avez déjà une demande en attente.");
        DonationRequest r = new DonationRequest();
        r.setDonationId(donationId);
        r.setRequesterId(userId);
        r.setMessage(message);
        r.setStatus(DonationRequestStatus.PENDING);
        r = donationRequests.save(r);
        notifications.notify(d.getOwnerId(), NotificationType.DONATION, "Demande de récupération", d.getTitle(), "/account/donations");
        return r;
    }

    @Transactional
    public DonationRequest decideDonation(Long userId, Long requestId, boolean accept) {
        DonationRequest r = donationRequests.findById(requestId).orElseThrow(() -> ApiException.notFound("Demande"));
        Donation d = donations.findByIdForUpdate(r.getDonationId()).orElseThrow(() -> ApiException.notFound("Don"));
        if (!d.getOwnerId().equals(userId)) throw ApiException.notFound("Demande");
        r = donationRequests.findById(requestId).orElseThrow();
        if (r.getStatus() != DonationRequestStatus.PENDING) throw ApiException.conflict("Demande déjà traitée.");
        if (accept) {
            if (d.getStatus() != DonationStatus.AVAILABLE) throw ApiException.conflict("Ce don n'est plus disponible.");
            r.setStatus(DonationRequestStatus.ACCEPTED);
            d.setStatus(DonationStatus.RESERVED);
            donations.save(d);
            for (DonationRequest o : donationRequests.findByDonationId(d.getId())) {
                if (!o.getId().equals(r.getId()) && o.getStatus() == DonationRequestStatus.PENDING) {
                    o.setStatus(DonationRequestStatus.REJECTED);
                    donationRequests.save(o);
                    notifications.notify(o.getRequesterId(), NotificationType.DONATION, "Demande non retenue", d.getTitle(), "/account/donations");
                }
            }
        } else {
            r.setStatus(DonationRequestStatus.REJECTED);
        }
        notifications.notify(r.getRequesterId(), NotificationType.DONATION, accept ? "Demande acceptée" : "Demande refusée", d.getTitle(), "/account/donations");
        return donationRequests.save(r);
    }

    @Transactional
    public DonationRequest withdrawDonation(Long userId, Long requestId) {
        DonationRequest r = donationRequests.findById(requestId).filter(x -> x.getRequesterId().equals(userId)).orElseThrow(() -> ApiException.notFound("Demande"));
        if (r.getStatus() != DonationRequestStatus.PENDING) throw ApiException.conflict("Seule une demande en attente peut être retirée.");
        r.setStatus(DonationRequestStatus.WITHDRAWN);
        return donationRequests.save(r);
    }
}
