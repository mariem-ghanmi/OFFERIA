package com.offeria.controller;

import com.offeria.dto.PageResponse;
import com.offeria.entity.*;
import com.offeria.repository.*;
import com.offeria.security.AuthUser;
import com.offeria.service.NotificationType;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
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
@RequestMapping("/api/notifications")
@Tag(name = "Notifications")
public class NotificationController {
    public record NotificationDto(Long id, String type, String title, String body, String linkUrl, LocalDateTime readAt, LocalDateTime createdAt) {}
    public record PrefDto(@NotBlank String type, boolean inApp, boolean email, boolean sms) {}

    private final NotificationRepository repo;
    private final NotificationPreferenceRepository prefs;

    public NotificationController(NotificationRepository repo, NotificationPreferenceRepository prefs) {
        this.repo = repo;
        this.prefs = prefs;
    }

    @GetMapping
    public PageResponse<NotificationDto> list(@RequestParam(defaultValue = "false") boolean unreadOnly, @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "20") int size, @AuthenticationPrincipal AuthUser u) {
        var pr = PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        Page<Notification> p = unreadOnly ? repo.findByUserIdAndReadAtIsNull(u.id(), pr) : repo.findByUserId(u.id(), pr);
        return PageResponse.of(p, n -> new NotificationDto(n.getId(), n.getType(), n.getTitle(), n.getBody(), n.getLinkUrl(), n.getReadAt(), n.getCreatedAt()));
    }

    @GetMapping("/unread-count")
    public Map<String, Long> unread(@AuthenticationPrincipal AuthUser u) { return Map.of("count", repo.countByUserIdAndReadAtIsNull(u.id())); }

    @PostMapping("/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void read(@PathVariable Long id, @AuthenticationPrincipal AuthUser u) {
        repo.findById(id).filter(n -> n.getUserId().equals(u.id())).ifPresent(n -> {
            if (n.getReadAt() == null) { n.setReadAt(LocalDateTime.now()); repo.save(n); }
        });
    }

    @PostMapping("/read-all")
    @Transactional
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void readAll(@AuthenticationPrincipal AuthUser u) { repo.markAllRead(u.id(), LocalDateTime.now()); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal AuthUser u) {
        repo.findById(id).filter(n -> n.getUserId().equals(u.id())).ifPresent(repo::delete);
    }

    @GetMapping("/preferences")
    public List<PrefDto> preferences(@AuthenticationPrincipal AuthUser u) {
        Map<String, NotificationPreference> m = prefs.findByUserId(u.id()).stream().collect(Collectors.toMap(NotificationPreference::getType, p -> p));
        List<PrefDto> out = new ArrayList<>();
        for (String t : NotificationType.ALL) {
            NotificationPreference p = m.get(t);
            out.add(new PrefDto(t, p == null || Boolean.TRUE.equals(p.getInApp()), p != null && Boolean.TRUE.equals(p.getEmail()), p != null && Boolean.TRUE.equals(p.getSms())));
        }
        return out;
    }

    @PutMapping("/preferences")
    @Transactional
    public List<PrefDto> savePreferences(@Valid @RequestBody List<PrefDto> list, @AuthenticationPrincipal AuthUser u) {
        for (PrefDto d : list) {
            if (!NotificationType.ALL.contains(d.type())) continue;
            NotificationPreference p = prefs.findByUserIdAndType(u.id(), d.type()).orElseGet(NotificationPreference::new);
            p.setUserId(u.id());
            p.setType(d.type());
            p.setInApp(d.inApp());
            p.setEmail(d.email());
            p.setSms(false); // aucun fournisseur SMS configuré : la préférence SMS n'est pas activable
            prefs.save(p);
        }
        return preferences(u);
    }
}
