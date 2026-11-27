package com.offeria.service;

import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.*;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

/** Tâches de fond : rappels de rendez-vous, expirations, nettoyage des jetons. Chaque tâche est idempotente. */
@Component
public class ScheduledJobs {
    private static final Logger log = LoggerFactory.getLogger(ScheduledJobs.class);
    private final AppointmentReminderRepository reminders;
    private final ReservationRepository reservations;
    private final NotificationService notifications;
    private final EntityManager em;

    public ScheduledJobs(AppointmentReminderRepository reminders, ReservationRepository reservations, NotificationService notifications, EntityManager em) {
        this.reminders = reminders;
        this.reservations = reservations;
        this.notifications = notifications;
        this.em = em;
    }

    @Scheduled(fixedDelay = 60_000, initialDelay = 30_000)
    @Transactional
    public void sendReminders() {
        for (AppointmentReminder r : reminders.findBySentAtIsNullAndRemindAtBefore(LocalDateTime.now())) {
            Reservation res = reservations.findById(r.getReservationId()).orElse(null);
            if (res != null && res.getStatus() == ReservationStatus.CONFIRMED && res.getStartAt().isAfter(LocalDateTime.now())) {
                notifications.notify(r.getUserId(), NotificationType.RESERVATION_REMINDER, "Rappel de rendez-vous",
                        "Rendez-vous le " + res.getStartAt().toLocalDate() + " à " + res.getStartAt().toLocalTime(), "/account/reservations");
            }
            r.setSentAt(LocalDateTime.now());
            reminders.save(r);
        }
    }

    @Scheduled(cron = "0 5 * * * *")
    @Transactional
    public void expire() {
        LocalDateTime now = LocalDateTime.now();
        int r = em.createQuery("update SearchRequest s set s.status = :e where s.status = :o and s.expiresAt is not null and s.expiresAt < :now")
                .setParameter("e", SearchRequestStatus.EXPIRED).setParameter("o", SearchRequestStatus.OPEN).setParameter("now", now).executeUpdate();
        int o = em.createQuery("update Offer f set f.status = :e where f.status = :p and f.requestId in (select s.id from SearchRequest s where s.status = :ex)")
                .setParameter("e", OfferStatus.EXPIRED).setParameter("p", OfferStatus.PENDING).setParameter("ex", SearchRequestStatus.EXPIRED).executeUpdate();
        if (r + o > 0) log.info("Expiration : {} demandes, {} offres", r, o);
    }

    @Scheduled(cron = "0 30 3 * * *")
    @Transactional
    public void cleanup() {
        LocalDateTime now = LocalDateTime.now();
        int t = em.createQuery("delete from OneTimeToken t where t.expiresAt < :d").setParameter("d", now.minusDays(7)).executeUpdate();
        int rt = em.createQuery("delete from RefreshToken t where t.expiresAt < :d").setParameter("d", now.minusDays(7)).executeUpdate();
        int n = em.createQuery("delete from Notification n where n.readAt is not null and n.readAt < :d").setParameter("d", now.minusDays(90)).executeUpdate();
        log.info("Nettoyage : {} jetons, {} refresh, {} notifications lues", t, rt, n);
    }
}
