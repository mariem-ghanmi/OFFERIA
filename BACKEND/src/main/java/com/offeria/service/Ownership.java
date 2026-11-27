package com.offeria.service;

import com.offeria.entity.*;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import org.springframework.stereotype.Service;

/** Résolution du propriétaire (utilisateur) d'une ressource : base des contrôles d'autorisation côté serveur. */
@Service
public class Ownership {
    private final ProductRepository products;
    private final ServiceListingRepository services;
    private final SearchRequestRepository requests;
    private final ProfessionalProjectRepository projects;
    private final DonationRepository donations;
    private final ProfessionalProfileRepository profiles;

    public Ownership(ProductRepository products, ServiceListingRepository services, SearchRequestRepository requests,
                     ProfessionalProjectRepository projects, DonationRepository donations,
                     ProfessionalProfileRepository profiles) {
        this.products = products;
        this.services = services;
        this.requests = requests;
        this.projects = projects;
        this.donations = donations;
        this.profiles = profiles;
    }

    /** @return l'id utilisateur propriétaire, ou null si la ressource n'existe pas. */
    public Long ownerOf(String entity, Long id) {
        if (id == null) return null;
        return switch (entity) {
            case "Product" -> products.findById(id).map(Product::getOwnerId).orElse(null);
            case "ServiceListing" -> services.findById(id).map(ServiceListing::getOwnerId).orElse(null);
            case "SearchRequest" -> requests.findById(id).map(SearchRequest::getOwnerId).orElse(null);
            case "Donation" -> donations.findById(id).map(Donation::getOwnerId).orElse(null);
            case "ProfessionalProject" -> projects.findById(id).map(p -> ownerOfProfile(p.getProfileId())).orElse(null);
            default -> throw new IllegalArgumentException("Entité parente inconnue : " + entity);
        };
    }

    public Long ownerOfProfile(Long profileId) {
        if (profileId == null) return null;
        return profiles.findById(profileId).map(ProfessionalProfile::getUserId).orElse(null);
    }

    public Long profileIdOfUser(Long userId) {
        return profiles.findByUserId(userId).map(ProfessionalProfile::getId).orElse(null);
    }

    public Long requireProfileId(Long userId) {
        Long id = profileIdOfUser(userId);
        if (id == null) {
            throw new ApiException(org.springframework.http.HttpStatus.CONFLICT, "PROFILE_REQUIRED",
                    "Créez d'abord votre profil professionnel.");
        }
        return id;
    }
}
