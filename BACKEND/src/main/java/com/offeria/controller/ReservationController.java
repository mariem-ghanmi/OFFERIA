package com.offeria.controller;

import com.offeria.dto.PageResponse;
import com.offeria.entity.*;
import com.offeria.enums.ReservationStatus;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import com.offeria.security.AuthUser;
import com.offeria.service.ReservationService;
import com.offeria.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@Tag(name = "Réservations")
public class ReservationController {
    public record CreateRequest(@NotNull Long serviceId, @NotNull LocalDateTime startAt, @Size(max = 2000) String description) {}
    public record ReasonRequest(@Size(max = 300) String reason) {}
    public record ReservationDto(Long id, Long clientId, String clientName, Long profileId, String providerName, Long serviceId,
                                 String serviceTitle, LocalDateTime startAt, LocalDateTime endAt, Integer durationMin,
                                 String description, String status, String cancelReason, LocalDateTime createdAt, boolean canReview) {}

    private final ReservationService service;
    private final ReservationRepository repo;
    private final ProfessionalProfileRepository profiles;
    private final ServiceListingRepository services;
    private final ReviewRepository reviews;
    private final UserService userService;

    public ReservationController(ReservationService service, ReservationRepository repo, ProfessionalProfileRepository profiles,
                                 ServiceListingRepository services, ReviewRepository reviews, UserService userService) {
        this.service = service;
        this.repo = repo;
        this.profiles = profiles;
        this.services = services;
        this.reviews = reviews;
        this.userService = userService;
    }

    @GetMapping("/api/public/slots")
    public List<String> slots(@RequestParam Long profileId, @RequestParam Long serviceId, @RequestParam LocalDate date) {
        return service.slots(profileId, serviceId, date);
    }

    @PostMapping("/api/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationDto create(@Valid @RequestBody CreateRequest r, @AuthenticationPrincipal AuthUser u) {
        return dto(List.of(service.create(u, r.serviceId(), r.startAt(), r.description()))).get(0);
    }

    @GetMapping("/api/reservations/mine")
    public PageResponse<ReservationDto> mine(@RequestParam(required = false) ReservationStatus status, @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "20") int size, @AuthenticationPrincipal AuthUser u) {
        var pr = PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by(Sort.Direction.DESC, "startAt"));
        Page<Reservation> p = status == null ? repo.findByClientId(u.id(), pr) : repo.findByClientIdAndStatus(u.id(), status, pr);
        return wrap(p);
    }

    @GetMapping("/api/reservations/received")
    public PageResponse<ReservationDto> received(@RequestParam(required = false) ReservationStatus status, @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "20") int size, @AuthenticationPrincipal AuthUser u) {
        Long pid = profileOf(u);
        var pr = PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by(Sort.Direction.DESC, "startAt"));
        Page<Reservation> p = status == null ? repo.findByProfileId(pid, pr) : repo.findByProfileIdAndStatus(pid, status, pr);
        return wrap(p);
    }

    @GetMapping("/api/reservations/calendar")
    public List<ReservationDto> calendar(@RequestParam LocalDate from, @RequestParam LocalDate to, @AuthenticationPrincipal AuthUser u) {
        if (to.isBefore(from) || from.plusDays(93).isBefore(to)) throw ApiException.badRequest("Période invalide (93 jours maximum).");
        List<Reservation> list = repo.findByProfileIdAndStartAtBetweenOrderByStartAt(profileOf(u), from.atStartOfDay(), to.plusDays(1).atStartOfDay()).stream()
                .filter(r -> r.getStatus() == ReservationStatus.PENDING || r.getStatus() == ReservationStatus.CONFIRMED || r.getStatus() == ReservationStatus.COMPLETED).toList();
        return dto(list);
    }

    @PostMapping("/api/reservations/{id}/confirm")
    public ReservationDto confirm(@PathVariable Long id, @AuthenticationPrincipal AuthUser u) { return dto(List.of(service.confirm(u, id))).get(0); }

    @PostMapping("/api/reservations/{id}/refuse")
    public ReservationDto refuse(@PathVariable Long id, @RequestBody(required = false) ReasonRequest r, @AuthenticationPrincipal AuthUser u) {
        return dto(List.of(service.refuse(u, id, r == null ? null : r.reason()))).get(0);
    }

    @PostMapping("/api/reservations/{id}/cancel")
    public ReservationDto cancel(@PathVariable Long id, @RequestBody(required = false) ReasonRequest r, @AuthenticationPrincipal AuthUser u) {
        return dto(List.of(service.cancel(u, id, r == null ? null : r.reason()))).get(0);
    }

    @PostMapping("/api/reservations/{id}/complete")
    public ReservationDto complete(@PathVariable Long id, @AuthenticationPrincipal AuthUser u) { return dto(List.of(service.complete(u, id))).get(0); }

    private Long profileOf(AuthUser u) {
        return profiles.findByUserId(u.id()).map(ProfessionalProfile::getId).orElseThrow(() -> ApiException.conflict("Créez d'abord votre profil professionnel."));
    }

    private PageResponse<ReservationDto> wrap(Page<Reservation> p) {
        List<ReservationDto> d = dto(p.getContent());
        return new PageResponse<>(d, p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages());
    }

    private List<ReservationDto> dto(List<Reservation> list) {
        if (list.isEmpty()) return List.of();
        Map<Long, ServiceListing> sv = services.findAllById(list.stream().map(Reservation::getServiceId).collect(Collectors.toSet())).stream()
                .collect(Collectors.toMap(ServiceListing::getId, x -> x));
        Map<Long, ProfessionalProfile> pf = profiles.findAllById(list.stream().map(Reservation::getProfileId).collect(Collectors.toSet())).stream()
                .collect(Collectors.toMap(ProfessionalProfile::getId, x -> x));
        Map<Long, String> names = userService.displayNames(list.stream().map(Reservation::getClientId).collect(Collectors.toSet()));
        List<ReservationDto> out = new ArrayList<>();
        for (Reservation r : list) {
            boolean can = r.getStatus() == ReservationStatus.COMPLETED
                    && !reviews.existsByReviewerIdAndOperationTypeAndOperationId(r.getClientId(), com.offeria.enums.ReviewOperationType.RESERVATION, r.getId());
            out.add(new ReservationDto(r.getId(), r.getClientId(), names.get(r.getClientId()), r.getProfileId(),
                    pf.containsKey(r.getProfileId()) ? pf.get(r.getProfileId()).getDisplayName() : null, r.getServiceId(),
                    sv.containsKey(r.getServiceId()) ? sv.get(r.getServiceId()).getTitle() : null, r.getStartAt(), r.getEndAt(),
                    r.getDurationMin(), r.getDescription(), r.getStatus().name(), r.getCancelReason(), r.getCreatedAt(), can));
        }
        return out;
    }
}
