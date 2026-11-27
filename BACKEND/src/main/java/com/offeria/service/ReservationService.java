package com.offeria.service;

import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import com.offeria.security.AuthUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Réservations. Les disponibilités sont toujours vérifiées côté serveur. Le profil du prestataire est verrouillé
 * (verrou pessimiste) pendant la création/confirmation : deux demandes simultanées ne peuvent pas confirmer des
 * créneaux qui se chevauchent. Une réservation en attente ne bloque pas le créneau ; seule la confirmation le fait.
 */
@Service
public class ReservationService {
    private static final List<ReservationStatus> BLOCKING = List.of(ReservationStatus.CONFIRMED);
    private final ReservationRepository reservations;
    private final ProfessionalProfileRepository profiles;
    private final ServiceListingRepository services;
    private final ProfessionalAvailabilityRepository availabilities;
    private final UnavailablePeriodRepository unavailable;
    private final AppointmentReminderRepository reminders;
    private final NotificationService notifications;
    private final LoyaltyService loyalty;
    private final SettingService settings;

    public ReservationService(ReservationRepository reservations, ProfessionalProfileRepository profiles, ServiceListingRepository services,
                              ProfessionalAvailabilityRepository availabilities, UnavailablePeriodRepository unavailable,
                              AppointmentReminderRepository reminders, NotificationService notifications, LoyaltyService loyalty, SettingService settings) {
        this.reservations = reservations;
        this.profiles = profiles;
        this.services = services;
        this.availabilities = availabilities;
        this.unavailable = unavailable;
        this.reminders = reminders;
        this.notifications = notifications;
        this.loyalty = loyalty;
        this.settings = settings;
    }

    /** @return un message décrivant le problème, ou vide si le créneau est réservable. */
    public Optional<String> problem(Long profileId, LocalDateTime start, LocalDateTime end, Long excludeReservationId) {
        if (!end.isAfter(start)) return Optional.of("L'heure de fin doit suivre l'heure de début.");
        if (!start.toLocalDate().equals(end.toLocalDate())) return Optional.of("Une réservation doit tenir dans une seule journée.");
        int dow = start.getDayOfWeek().getValue();
        boolean inRule = availabilities.findByProfileIdAndActiveTrue(profileId).stream().anyMatch(a ->
                a.getDayOfWeek() == dow && !start.toLocalTime().isBefore(LocalTime.parse(a.getStartTime()))
                        && !end.toLocalTime().isAfter(LocalTime.parse(a.getEndTime())));
        if (!inRule) return Optional.of("Ce créneau est en dehors des disponibilités du prestataire.");
        if (!unavailable.findByProfileIdAndStartAtLessThanAndEndAtGreaterThan(profileId, end, start).isEmpty())
            return Optional.of("Le prestataire est indisponible sur cette période.");
        boolean overlap = reservations.findByProfileIdAndStatusInAndStartAtLessThanAndEndAtGreaterThan(profileId, BLOCKING, end, start)
                .stream().anyMatch(r -> !r.getId().equals(excludeReservationId));
        if (overlap) return Optional.of("Ce créneau est déjà réservé.");
        return Optional.empty();
    }

    @Transactional(readOnly = true)
    public List<String> slots(Long profileId, Long serviceId, LocalDate date) {
        ServiceListing s = services.findById(serviceId).orElseThrow(() -> ApiException.notFound("Service"));
        int duration = s.getEstimatedDurationMin() == null ? 60 : s.getEstimatedDurationMin();
        int dow = date.getDayOfWeek().getValue();
        List<String> out = new ArrayList<>();
        LocalDateTime earliest = LocalDateTime.now().plusHours(1);
        for (ProfessionalAvailability a : availabilities.findByProfileIdAndActiveTrue(profileId)) {
            if (a.getDayOfWeek() != dow) continue;
            LocalTime t = LocalTime.parse(a.getStartTime());
            LocalTime limit = LocalTime.parse(a.getEndTime());
            while (!t.plusMinutes(duration).isAfter(limit) && t.plusMinutes(duration).isAfter(t)) {
                LocalDateTime st = date.atTime(t);
                if (st.isAfter(earliest) && problem(profileId, st, st.plusMinutes(duration), null).isEmpty()) out.add(t.toString());
                t = t.plusMinutes(30);
            }
        }
        return out.stream().distinct().sorted().toList();
    }

    @Transactional
    public Reservation create(AuthUser u, Long serviceId, LocalDateTime start, String description) {
        ServiceListing s = services.findById(serviceId).orElseThrow(() -> ApiException.notFound("Service"));
        if (s.getStatus() != ServiceListingStatus.PUBLISHED) throw ApiException.conflict("Ce service n'est pas réservable.");
        if (s.getOwnerId().equals(u.id())) throw ApiException.badRequest("Vous ne pouvez pas réserver votre propre service.");
        ProfessionalProfile p = profiles.findByUserId(s.getOwnerId()).filter(x -> Boolean.TRUE.equals(x.getActive()))
                .orElseThrow(() -> ApiException.conflict("Le prestataire n'a pas de profil professionnel actif."));
        if (start.isBefore(LocalDateTime.now().plusMinutes(30))) throw ApiException.badRequest("Le créneau doit être dans le futur.");
        profiles.lockById(p.getId()); // sérialise les réservations de ce prestataire
        int duration = s.getEstimatedDurationMin() == null ? 60 : s.getEstimatedDurationMin();
        LocalDateTime end = start.plusMinutes(duration);
        problem(p.getId(), start, end, null).ifPresent(m -> { throw ApiException.conflict(m); });
        if (reservations.countByClientIdAndStatus(u.id(), ReservationStatus.PENDING) >= settings.getInt("reservation.max-pending-per-client", 10))
            throw ApiException.conflict("Trop de réservations en attente.");
        Reservation r = new Reservation();
        r.setClientId(u.id());
        r.setProfileId(p.getId());
        r.setServiceId(serviceId);
        r.setStartAt(start);
        r.setEndAt(end);
        r.setDurationMin(duration);
        r.setDescription(description);
        r.setStatus(ReservationStatus.PENDING);
        r = reservations.save(r);
        notifications.notify(p.getUserId(), NotificationType.RESERVATION_NEW, "Nouvelle demande de réservation",
                s.getTitle() + " — " + start.toLocalDate() + " " + start.toLocalTime(), "/pro/reservations");
        return r;
    }

    private Reservation load(Long id) { return reservations.findById(id).orElseThrow(() -> ApiException.notFound("Réservation")); }

    private Long providerUser(Reservation r) {
        return profiles.findById(r.getProfileId()).map(ProfessionalProfile::getUserId).orElseThrow(() -> ApiException.notFound("Prestataire"));
    }

    @Transactional
    public Reservation confirm(AuthUser u, Long id) {
        Reservation r = load(id);
        if (!providerUser(r).equals(u.id())) throw ApiException.notFound("Réservation");
        profiles.lockById(r.getProfileId());
        r = load(id);
        if (r.getStatus() != ReservationStatus.PENDING) throw ApiException.conflict("Seule une réservation en attente peut être confirmée.");
        if (r.getStartAt().isBefore(LocalDateTime.now())) throw ApiException.conflict("Ce créneau est déjà passé.");
        problem(r.getProfileId(), r.getStartAt(), r.getEndAt(), r.getId()).ifPresent(m -> { throw ApiException.conflict(m); });
        r.setStatus(ReservationStatus.CONFIRMED);
        r = reservations.save(r);
        LocalDateTime now = LocalDateTime.now();
        for (Long target : List.of(r.getClientId(), u.id())) {
            for (int hours : new int[]{24, 1}) {
                LocalDateTime when = r.getStartAt().minusHours(hours);
                if (when.isAfter(now)) {
                    AppointmentReminder ar = new AppointmentReminder();
                    ar.setReservationId(r.getId());
                    ar.setUserId(target);
                    ar.setRemindAt(when);
                    ar.setChannel(AppointmentReminderChannel.IN_APP);
                    reminders.save(ar);
                }
            }
        }
        notifications.notify(r.getClientId(), NotificationType.RESERVATION_CONFIRMED, "Réservation confirmée",
                "Rendez-vous le " + r.getStartAt().toLocalDate() + " à " + r.getStartAt().toLocalTime(), "/account/reservations");
        return r;
    }

    @Transactional
    public Reservation refuse(AuthUser u, Long id, String reason) {
        Reservation r = load(id);
        if (!providerUser(r).equals(u.id())) throw ApiException.notFound("Réservation");
        if (r.getStatus() != ReservationStatus.PENDING) throw ApiException.conflict("Seule une réservation en attente peut être refusée.");
        r.setStatus(ReservationStatus.REFUSED);
        r.setCancelReason(cut(reason));
        r.setCancelledBy(u.id());
        notifications.notify(r.getClientId(), NotificationType.RESERVATION_CANCELLED, "Réservation refusée", cut(reason), "/account/reservations");
        return reservations.save(r);
    }

    @Transactional
    public Reservation cancel(AuthUser u, Long id, String reason) {
        Reservation r = load(id);
        Long provider = providerUser(r);
        boolean isClient = r.getClientId().equals(u.id());
        if (!isClient && !provider.equals(u.id())) throw ApiException.notFound("Réservation");
        if (r.getStatus() != ReservationStatus.PENDING && r.getStatus() != ReservationStatus.CONFIRMED)
            throw ApiException.conflict("Cette réservation ne peut plus être annulée.");
        r.setStatus(ReservationStatus.CANCELLED);
        r.setCancelReason(cut(reason));
        r.setCancelledBy(u.id());
        reminders.deleteByReservationIdAndSentAtIsNull(r.getId());
        notifications.notify(isClient ? provider : r.getClientId(), NotificationType.RESERVATION_CANCELLED, "Réservation annulée",
                cut(reason), isClient ? "/pro/reservations" : "/account/reservations");
        return reservations.save(r);
    }

    @Transactional
    public Reservation complete(AuthUser u, Long id) {
        Reservation r = load(id);
        if (!providerUser(r).equals(u.id())) throw ApiException.notFound("Réservation");
        if (r.getStatus() != ReservationStatus.CONFIRMED) throw ApiException.conflict("Seule une réservation confirmée peut être terminée.");
        if (r.getStartAt().isAfter(LocalDateTime.now())) throw ApiException.conflict("La prestation n'a pas encore commencé.");
        r.setStatus(ReservationStatus.COMPLETED);
        r = reservations.save(r);
        if (!r.getClientId().equals(u.id())) {
            loyalty.award(r.getClientId(), settings.getInt("loyalty.points.reservation-completed", 50), "Prestation terminée", "RESERVATION", String.valueOf(r.getId()));
        }
        notifications.notify(r.getClientId(), NotificationType.RESERVATION_CONFIRMED, "Prestation terminée", "Vous pouvez maintenant laisser un avis.", "/account/reservations");
        return r;
    }

    private static String cut(String s) { return s == null ? null : (s.length() > 300 ? s.substring(0, 300) : s); }
}
