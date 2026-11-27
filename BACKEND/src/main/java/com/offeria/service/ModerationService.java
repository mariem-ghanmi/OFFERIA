package com.offeria.service;

import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Accès générique aux cibles de signalement : existence, auteur, suspension du contenu. */
@Service
public class ModerationService {
    private final ProductRepository products;
    private final ServiceListingRepository services;
    private final ProfessionalProjectRepository projects;
    private final SearchRequestRepository requests;
    private final ReviewRepository reviews;
    private final MessageRepository messages;
    private final ConversationRepository conversations;
    private final UserRepository users;
    private final Ownership ownership;
    private final ReviewService reviewService;

    public ModerationService(ProductRepository products, ServiceListingRepository services, ProfessionalProjectRepository projects,
                             SearchRequestRepository requests, ReviewRepository reviews, MessageRepository messages,
                             ConversationRepository conversations, UserRepository users, Ownership ownership, ReviewService reviewService) {
        this.products = products;
        this.services = services;
        this.projects = projects;
        this.requests = requests;
        this.reviews = reviews;
        this.messages = messages;
        this.conversations = conversations;
        this.users = users;
        this.ownership = ownership;
        this.reviewService = reviewService;
    }

    /** @return l'identifiant de l'utilisateur concerné (auteur/propriétaire) ou null si la cible n'existe pas. */
    public Long ownerOfTarget(ReportTargetType type, Long id) {
        return switch (type) {
            case USER -> users.existsById(id) ? id : null;
            case PRODUCT -> ownership.ownerOf("Product", id);
            case SERVICE -> ownership.ownerOf("ServiceListing", id);
            case PROJECT -> ownership.ownerOf("ProfessionalProject", id);
            case REQUEST -> ownership.ownerOf("SearchRequest", id);
            case REVIEW -> reviews.findById(id).map(Review::getReviewerId).orElse(null);
            case MESSAGE -> messages.findById(id).map(Message::getSenderId).orElse(null);
        };
    }

    public boolean isMessageParticipant(Long userId, Long messageId) {
        return messages.findById(messageId).flatMap(m -> conversations.findById(m.getConversationId()))
                .map(c -> c.getParticipantA().equals(userId) || c.getParticipantB().equals(userId)).orElse(false);
    }

    @Transactional
    public void suspendContent(ReportTargetType type, Long id) {
        switch (type) {
            case PRODUCT -> products.findById(id).ifPresent(p -> { p.setStatus(ProductStatus.SUSPENDED); products.save(p); });
            case SERVICE -> services.findById(id).ifPresent(s -> { s.setStatus(ServiceListingStatus.SUSPENDED); services.save(s); });
            case PROJECT -> projects.findById(id).ifPresent(p -> { p.setStatus(ProfessionalProjectStatus.SUSPENDED); projects.save(p); });
            case REQUEST -> requests.findById(id).ifPresent(r -> { r.setStatus(SearchRequestStatus.SUSPENDED); requests.save(r); });
            case REVIEW -> reviewService.setStatus(id, ReviewStatus.HIDDEN);
            case MESSAGE -> messages.findById(id).ifPresent(m -> { m.setHidden(true); messages.save(m); });
            case USER -> throw ApiException.badRequest("Pour un utilisateur, utilisez « suspendre le compte ».");
        }
    }
}
