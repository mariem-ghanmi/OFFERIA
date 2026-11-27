package com.offeria.controller;

import com.offeria.dto.PageResponse;
import com.offeria.entity.*;
import com.offeria.repository.*;
import com.offeria.security.AuthUser;
import com.offeria.service.OfferService;
import com.offeria.service.OfferService.OfferInput;
import com.offeria.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/offers")
@Tag(name = "Offres et propositions")
public class OfferController {
    public record OfferRequest(@NotNull Long requestId, @NotNull @DecimalMin("0") BigDecimal price, @NotBlank @Size(max = 5000) String description,
                               @Min(0) Integer estimatedDurationDays, @Size(max = 200) String availability, @Size(max = 3000) String conditions,
                               LocalDate validUntil, Long attachmentFileId) {}
    public record OfferDto(Long id, Long requestId, Long senderId, String senderName, Long senderProfileId, String senderProfileSlug,
                           boolean senderVerified, BigDecimal senderRating, Integer senderRatingCount, BigDecimal price, String description,
                           Integer estimatedDurationDays, String availability, String conditions, LocalDate validUntil, Long attachmentFileId,
                           String status, LocalDateTime createdAt) {}

    private final OfferService service;
    private final OfferRepository repo;
    private final SearchRequestRepository requests;
    private final ProfessionalProfileRepository pros;
    private final UserService userService;

    public OfferController(OfferService service, OfferRepository repo, SearchRequestRepository requests, ProfessionalProfileRepository pros, UserService userService) {
        this.service = service;
        this.repo = repo;
        this.requests = requests;
        this.pros = pros;
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OfferDto create(@Valid @RequestBody OfferRequest r, @AuthenticationPrincipal AuthUser u) {
        return dto(List.of(service.create(u.id(), new OfferInput(r.requestId(), r.price(), r.description(), r.estimatedDurationDays(),
                r.availability(), r.conditions(), r.validUntil(), r.attachmentFileId())))).get(0);
    }

    @GetMapping("/request/{requestId}")
    public List<OfferDto> forRequest(@PathVariable Long requestId, @AuthenticationPrincipal AuthUser u) {
        return dto(service.visibleForRequest(u.id(), u.isAdmin(), requestId));
    }

    @GetMapping("/mine")
    public PageResponse<OfferDto> mine(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @AuthenticationPrincipal AuthUser u) {
        var p = repo.findBySenderId(u.id(), PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by(Sort.Direction.DESC, "createdAt")));
        return new PageResponse<>(dto(p.getContent()), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages());
    }

    /** Propositions reçues sur mes demandes. */
    @GetMapping("/received")
    public List<OfferDto> received(@AuthenticationPrincipal AuthUser u) {
        List<Long> ids = requests.findByOwnerId(u.id()).stream().map(SearchRequest::getId).toList();
        if (ids.isEmpty()) return List.of();
        return dto(repo.findByRequestIdIn(ids));
    }

    @PostMapping("/{id}/accept")
    public OfferDto accept(@PathVariable Long id, @AuthenticationPrincipal AuthUser u) { return dto(List.of(service.accept(u.id(), id))).get(0); }

    @PostMapping("/{id}/reject")
    public OfferDto reject(@PathVariable Long id, @AuthenticationPrincipal AuthUser u) { return dto(List.of(service.reject(u.id(), id))).get(0); }

    @PostMapping("/{id}/withdraw")
    public OfferDto withdraw(@PathVariable Long id, @AuthenticationPrincipal AuthUser u) { return dto(List.of(service.withdraw(u.id(), id))).get(0); }

    private List<OfferDto> dto(List<Offer> list) {
        if (list.isEmpty()) return List.of();
        Set<Long> senders = list.stream().map(Offer::getSenderId).collect(Collectors.toSet());
        Map<Long, String> names = userService.displayNames(senders);
        Map<Long, ProfessionalProfile> pf = pros.findByUserIdIn(senders).stream().collect(Collectors.toMap(ProfessionalProfile::getUserId, x -> x));
        List<OfferDto> out = new ArrayList<>();
        for (Offer o : list) {
            ProfessionalProfile p = pf.get(o.getSenderId());
            out.add(new OfferDto(o.getId(), o.getRequestId(), o.getSenderId(), names.get(o.getSenderId()), p == null ? null : p.getId(),
                    p == null ? null : p.getSlug(), p != null && Boolean.TRUE.equals(p.getVerified()), p == null ? null : p.getRatingAvg(),
                    p == null ? null : p.getRatingCount(), o.getPrice(), o.getDescription(), o.getEstimatedDurationDays(), o.getAvailability(),
                    o.getConditions(), o.getValidUntil(), o.getAttachmentFileId(), o.getStatus().name(), o.getCreatedAt()));
        }
        return out;
    }
}
