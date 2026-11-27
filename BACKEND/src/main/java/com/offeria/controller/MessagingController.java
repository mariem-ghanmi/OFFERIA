package com.offeria.controller;

import com.offeria.dto.PageResponse;
import com.offeria.entity.*;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import com.offeria.security.AuthUser;
import com.offeria.service.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@Tag(name = "Messagerie")
public class MessagingController {
    public record StartRequest(@NotNull Long recipientId, @Size(max = 40) String contextType, Long contextId, @Size(max = 2000) String firstMessage) {}
    public record SendRequest(@NotBlank @Size(max = 2000) String body) {}
    public record ConversationDto(Long id, Long otherUserId, String otherName, Long otherAvatarFileId, String lastMessage, LocalDateTime lastMessageAt,
                                  long unread, String contextType, Long contextId, boolean blocked) {}
    public record MessageDto(Long id, Long conversationId, Long senderId, String body, LocalDateTime createdAt, LocalDateTime readAt, boolean mine) {}
    public record BlockDto(Long userId, String name) {}

    private final MessagingService service;
    private final ConversationRepository conversations;
    private final MessageRepository messages;
    private final BlockedUserRepository blocks;
    private final UserService userService;

    public MessagingController(MessagingService service, ConversationRepository conversations, MessageRepository messages,
                               BlockedUserRepository blocks, UserService userService) {
        this.service = service;
        this.conversations = conversations;
        this.messages = messages;
        this.blocks = blocks;
        this.userService = userService;
    }

    @PostMapping("/api/conversations")
    @ResponseStatus(HttpStatus.CREATED)
    public ConversationDto start(@Valid @RequestBody StartRequest r, @AuthenticationPrincipal AuthUser u) {
        Conversation c = service.start(u.id(), r.recipientId(), r.contextType(), r.contextId());
        if (r.firstMessage() != null && !r.firstMessage().isBlank()) service.send(u.id(), c.getId(), r.firstMessage());
        return list(List.of(c), u.id()).get(0);
    }

    @GetMapping("/api/conversations")
    public List<ConversationDto> mine(@AuthenticationPrincipal AuthUser u) {
        return list(conversations.findByParticipantAOrParticipantBOrderByLastMessageAtDesc(u.id(), u.id()), u.id());
    }

    @GetMapping("/api/conversations/{id}/messages")
    public PageResponse<MessageDto> history(@PathVariable Long id, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "50") int size,
                                            @AuthenticationPrincipal AuthUser u) {
        service.requireParticipant(u.id(), id);
        var p = messages.findByConversationIdAndHiddenFalse(id, PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by(Sort.Direction.DESC, "createdAt", "id")));
        return PageResponse.of(p, m -> new MessageDto(m.getId(), m.getConversationId(), m.getSenderId(), m.getBody(), m.getCreatedAt(), m.getReadAt(), m.getSenderId().equals(u.id())));
    }

    @PostMapping("/api/conversations/{id}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageDto send(@PathVariable Long id, @Valid @RequestBody SendRequest r, @AuthenticationPrincipal AuthUser u) {
        Message m = service.send(u.id(), id, r.body());
        return new MessageDto(m.getId(), id, m.getSenderId(), m.getBody(), m.getCreatedAt(), null, true);
    }

    @PostMapping("/api/conversations/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void read(@PathVariable Long id, @AuthenticationPrincipal AuthUser u) { service.markRead(u.id(), id); }

    @GetMapping("/api/messages/unread-count")
    public Map<String, Long> unread(@AuthenticationPrincipal AuthUser u) {
        long n = 0;
        for (Conversation c : conversations.findByParticipantAOrParticipantBOrderByLastMessageAtDesc(u.id(), u.id()))
            n += messages.countByConversationIdAndSenderIdNotAndReadAtIsNullAndHiddenFalse(c.getId(), u.id());
        return Map.of("count", n);
    }

    // ---- blocage
    @GetMapping("/api/blocks")
    public List<BlockDto> blocked(@AuthenticationPrincipal AuthUser u) {
        List<Long> ids = blocks.findByUserId(u.id()).stream().map(BlockedUser::getBlockedUserId).toList();
        Map<Long, String> names = userService.displayNames(ids);
        return ids.stream().map(i -> new BlockDto(i, names.get(i))).toList();
    }

    @PostMapping("/api/blocks/{userId}")
    @ResponseStatus(HttpStatus.CREATED)
    public void block(@PathVariable Long userId, @AuthenticationPrincipal AuthUser u) {
        if (userId.equals(u.id())) throw ApiException.badRequest("Vous ne pouvez pas vous bloquer vous-même.");
        if (!blocks.existsByUserIdAndBlockedUserId(u.id(), userId)) {
            BlockedUser b = new BlockedUser();
            b.setUserId(u.id());
            b.setBlockedUserId(userId);
            blocks.save(b);
        }
    }

    @DeleteMapping("/api/blocks/{userId}")
    @Transactional
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unblock(@PathVariable Long userId, @AuthenticationPrincipal AuthUser u) { blocks.deleteByUserIdAndBlockedUserId(u.id(), userId); }

    private List<ConversationDto> list(List<Conversation> convs, Long me) {
        Set<Long> others = convs.stream().map(c -> c.getParticipantA().equals(me) ? c.getParticipantB() : c.getParticipantA()).collect(Collectors.toSet());
        Map<Long, com.offeria.dto.auth.AuthDtos.PublicUser> cards = userService.publicCards(others, true).stream().collect(Collectors.toMap(c -> c.id(), c -> c));
        List<ConversationDto> out = new ArrayList<>();
        for (Conversation c : convs) {
            Long other = c.getParticipantA().equals(me) ? c.getParticipantB() : c.getParticipantA();
            var card = cards.get(other);
            Message last = messages.findFirstByConversationIdAndHiddenFalseOrderByCreatedAtDesc(c.getId()).orElse(null);
            out.add(new ConversationDto(c.getId(), other, card == null ? "Utilisateur" : card.displayName(), card == null ? null : card.avatarFileId(),
                    last == null ? null : last.getBody(), c.getLastMessageAt(), messages.countByConversationIdAndSenderIdNotAndReadAtIsNullAndHiddenFalse(c.getId(), me),
                    c.getContextType(), c.getContextId(), service.isBlocked(me, other)));
        }
        return out;
    }
}
