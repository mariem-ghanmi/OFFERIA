package com.offeria.service;

import com.offeria.entity.Notification;
import com.offeria.entity.NotificationPreference;
import com.offeria.entity.User;
import com.offeria.repository.NotificationPreferenceRepository;
import com.offeria.repository.NotificationRepository;
import com.offeria.repository.UserRepository;
import org.springframework.stereotype.Service;

/** Notifications internes (toujours locales). E-mail seulement si la préférence est active ET un service e-mail réel est configuré. */
@Service
public class NotificationService {
    private final NotificationRepository repo;
    private final NotificationPreferenceRepository prefs;
    private final UserRepository users;
    private final MailService mail;

    public NotificationService(NotificationRepository repo, NotificationPreferenceRepository prefs, UserRepository users, MailService mail) {
        this.repo = repo;
        this.prefs = prefs;
        this.users = users;
        this.mail = mail;
    }

    public void notify(Long userId, String type, String title, String body, String link) {
        if (userId == null) return;
        NotificationPreference p = prefs.findByUserIdAndType(userId, type).orElse(null);
        boolean inApp = p == null || Boolean.TRUE.equals(p.getInApp());
        if (inApp) {
            Notification n = new Notification();
            n.setUserId(userId);
            n.setType(type);
            n.setTitle(truncate(title, 200));
            n.setBody(truncate(body, 500));
            n.setLinkUrl(truncate(link, 300));
            repo.save(n);
        }
        if (p != null && Boolean.TRUE.equals(p.getEmail()) && mail.realSendingEnabled()) {
            User u = users.findById(userId).orElse(null);
            if (u != null && u.isEmailVerified()) mail.send(u.getEmail(), title, body == null ? title : body, false);
        }
    }

    public void notifyAdmins(String title, String body, String link) {
        for (User a : users.findActiveAdmins()) notify(a.getId(), NotificationType.ADMIN_ALERT, title, body, link);
    }

    private static String truncate(String s, int n) { return s == null ? null : (s.length() > n ? s.substring(0, n) : s); }
}
