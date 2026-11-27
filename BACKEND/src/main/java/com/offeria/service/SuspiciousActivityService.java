package com.offeria.service;

import com.offeria.entity.SuspiciousActivity;
import com.offeria.enums.SuspiciousActivityStatus;
import com.offeria.repository.SuspiciousActivityRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

/**
 * Détection d'activités suspectes (module 29). Les règles sont explicites (voir DOCUMENTATION/REGLES_DETECTION.md)
 * et leurs seuils sont modifiables dans les paramètres. Un signalement est créé pour examen humain :
 * aucun compte n'est bloqué automatiquement sur simple suspicion.
 */
@Service
public class SuspiciousActivityService {
    private final SuspiciousActivityRepository repo;
    private final NotificationService notifications;

    public SuspiciousActivityService(SuspiciousActivityRepository repo, NotificationService notifications) {
        this.repo = repo;
        this.notifications = notifications;
    }

    public void flag(Long userId, String ruleCode, String detail, int score) {
        if (repo.existsByUserIdAndRuleCodeAndStatusAndCreatedAtAfter(userId, ruleCode, SuspiciousActivityStatus.OPEN,
                LocalDateTime.now().minusHours(1))) return;
        SuspiciousActivity s = new SuspiciousActivity();
        s.setUserId(userId);
        s.setRuleCode(ruleCode);
        s.setDetail(detail == null ? null : (detail.length() > 500 ? detail.substring(0, 500) : detail));
        s.setStatus(SuspiciousActivityStatus.OPEN);
        s.setScore(score);
        repo.save(s);
        notifications.notifyAdmins("Activité suspecte : " + ruleCode, detail, "/admin/suspicious");
    }
}
