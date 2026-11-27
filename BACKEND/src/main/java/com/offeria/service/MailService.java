package com.offeria.service;

import com.offeria.config.AppProperties;
import com.offeria.entity.EmailOutbox;
import com.offeria.enums.EmailOutboxStatus;
import com.offeria.repository.EmailOutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Envoi d'e-mails. Si offeria.mail.enabled=false (défaut en local), AUCUN e-mail réel n'est envoyé : le message est
 * conservé dans la « boîte de développement » (table email_outbox, statut DEV_STORED, consultable par l'administrateur).
 */
@Service
public class MailService {
    private static final Logger log = LoggerFactory.getLogger(MailService.class);
    private final AppProperties props;
    private final EmailOutboxRepository outbox;
    private final ObjectProvider<JavaMailSender> sender;

    public MailService(AppProperties props, EmailOutboxRepository outbox, ObjectProvider<JavaMailSender> sender) {
        this.props = props;
        this.outbox = outbox;
        this.sender = sender;
    }

    public boolean realSendingEnabled() { return props.mail().enabled() && sender.getIfAvailable() != null; }

    public void send(String to, String subject, String body, boolean containsSecretLink) {
        EmailOutbox m = new EmailOutbox();
        m.setToAddress(to);
        m.setSubject(subject);
        if (realSendingEnabled()) {
            try {
                SimpleMailMessage msg = new SimpleMailMessage();
                msg.setFrom(props.mail().from());
                msg.setTo(to);
                msg.setSubject(subject);
                msg.setText(body);
                sender.getObject().send(msg);
                m.setStatus(EmailOutboxStatus.SENT);
                m.setBody(containsSecretLink ? "[contenu non conservé]" : body);
            } catch (Exception e) {
                m.setStatus(EmailOutboxStatus.FAILED);
                m.setError(e.getClass().getSimpleName());
                m.setBody("[contenu non conservé]");
                log.warn("Échec d'envoi d'e-mail : {}", e.getClass().getSimpleName());
            }
        } else {
            m.setStatus(EmailOutboxStatus.DEV_STORED);
            m.setBody(body);
            log.info("E-mail de développement enregistré (aucun envoi réel) : « {} »", subject);
        }
        outbox.save(m);
    }
}
