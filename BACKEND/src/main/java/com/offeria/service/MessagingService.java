package com.offeria.service;

import com.offeria.entity.*;
import com.offeria.enums.UserStatus;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

/** Messagerie interne : seuls les deux participants accèdent à une conversation ; blocage dans les deux sens. */
@Service
public class MessagingService {
    private final ConversationRepository conversations;
    private final MessageRepository messages;
    private final BlockedUserRepository blocks;
    private final UserRepository users;
    private final NotificationService notifications;
    private final UserService userService;

    public MessagingService(ConversationRepository conversations, MessageRepository messages, BlockedUserRepository blocks, UserRepository users,
                            NotificationService notifications, UserService userService) {
        this.conversations = conversations;
        this.messages = messages;
        this.blocks = blocks;
        this.users = users;
        this.notifications = notifications;
        this.userService = userService;
    }

    public boolean isBlocked(Long a, Long b) {
        return blocks.existsByUserIdAndBlockedUserId(a, b) || blocks.existsByUserIdAndBlockedUserId(b, a);
    }

    public Conversation requireParticipant(Long userId, Long conversationId) {
        Conversation c = conversations.findById(conversationId).orElseThrow(() -> ApiException.notFound("Conversation"));
        if (!c.getParticipantA().equals(userId) && !c.getParticipantB().equals(userId)) throw ApiException.notFound("Conversation");
        return c;
    }

    @Transactional
    public Conversation start(Long userId, Long recipientId, String contextType, Long contextId) {
        if (userId.equals(recipientId)) throw ApiException.badRequest("Vous ne pouvez pas vous écrire à vous-même.");
        User r = users.findById(recipientId).filter(x -> x.getStatus() == UserStatus.ACTIVE).orElseThrow(() -> ApiException.notFound("Destinataire"));
        if (isBlocked(userId, r.getId())) throw ApiException.forbidden("Vous ne pouvez pas contacter cet utilisateur.");
        long a = Math.min(userId, recipientId), b = Math.max(userId, recipientId);
        return conversations.findByParticipantAAndParticipantB(a, b).orElseGet(() -> {
            Conversation c = new Conversation();
            c.setParticipantA(a);
            c.setParticipantB(b);
            c.setContextType(contextType == null ? null : contextType.substring(0, Math.min(40, contextType.length())));
            c.setContextId(contextId);
            c.setLastMessageAt(LocalDateTime.now());
            return conversations.save(c);
        });
    }

    @Transactional
    public Message send(Long userId, Long conversationId, String body) {
        Conversation c = requireParticipant(userId, conversationId);
        Long other = c.getParticipantA().equals(userId) ? c.getParticipantB() : c.getParticipantA();
        if (isBlocked(userId, other)) throw ApiException.forbidden("Vous ne pouvez pas envoyer de message à cet utilisateur.");
        if (users.findById(other).map(o -> o.getStatus() != UserStatus.ACTIVE).orElse(true)) throw ApiException.conflict("Ce destinataire n'est plus joignable.");
        String text = body == null ? "" : body.trim();
        if (text.isEmpty() || text.length() > 2000) throw ApiException.badRequest("Le message doit contenir entre 1 et 2000 caractères.");
        if (messages.countBySenderIdAndCreatedAtAfter(userId, LocalDateTime.now().minusMinutes(1)) >= 30)
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "RATE_LIMITED", "Trop de messages envoyés, patientez un instant.");
        Message m = new Message();
        m.setConversationId(conversationId);
        m.setSenderId(userId);
        m.setBody(text);
        m = messages.save(m);
        c.setLastMessageAt(m.getCreatedAt());
        conversations.save(c);
        String name = userService.displayNames(java.util.List.of(userId)).getOrDefault(userId, "Un utilisateur");
        notifications.notify(other, NotificationType.MESSAGE_NEW, "Nouveau message de " + name, text.length() > 80 ? text.substring(0, 80) + "…" : text, "/account/messages/" + conversationId);
        return m;
    }

    @Transactional
    public void markRead(Long userId, Long conversationId) {
        requireParticipant(userId, conversationId);
        messages.markRead(conversationId, userId, LocalDateTime.now());
    }
}
