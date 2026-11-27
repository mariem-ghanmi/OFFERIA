package com.offeria.controller;

import com.offeria.entity.ConsentRecord;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import com.offeria.security.AuthUser;
import com.offeria.service.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/me")
@Tag(name = "Confidentialité / RGPD")
public class PrivacyController {
    public record ConsentRequest(@NotBlank @Size(max = 60) String consentType, boolean granted) {}
    public record DeletionRequest(@NotBlank String password) {}

    private final PrivacyService service;
    private final ConsentRecordRepository consents;
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public PrivacyController(PrivacyService service, ConsentRecordRepository consents, UserRepository users, PasswordEncoder encoder) {
        this.service = service;
        this.consents = consents;
        this.users = users;
        this.encoder = encoder;
    }

    /** État courant : dernier choix par type de consentement + éventuelle demande de suppression. */
    @GetMapping("/privacy")
    public Map<String, Object> privacy(@AuthenticationPrincipal AuthUser u) {
        Map<String, Map<String, Object>> latest = new LinkedHashMap<>();
        for (var c : consents.findByUserIdOrderByCreatedAtDesc(u.id())) { // trié du plus récent au plus ancien : on garde le premier
            latest.computeIfAbsent(c.getConsentType(), k -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("consentType", c.getConsentType());
                m.put("granted", Boolean.TRUE.equals(c.getGranted()));
                m.put("createdAt", c.getCreatedAt());
                return m;
            });
        }
        LocalDateTime at = users.findById(u.id()).map(x -> x.getDeletionRequestedAt()).orElse(null);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("consents", new ArrayList<>(latest.values()));
        out.put("deletionRequestedAt", at);
        out.put("deletionDate", at == null ? null : at.plusDays(service.graceDays()));
        out.put("graceDays", service.graceDays());
        return out;
    }

    @PutMapping("/privacy/consents")
    public Map<String, Object> consent(@Valid @RequestBody ConsentRequest r, @AuthenticationPrincipal AuthUser u, HttpServletRequest req) {
        ConsentRecord c = service.setConsent(u.id(), r.consentType(), r.granted(), ClientInfo.of(req).ip());
        return Map.of("consentType", c.getConsentType(), "granted", r.granted());
    }

    @GetMapping("/export")
    public ResponseEntity<Map<String, Object>> export(@AuthenticationPrincipal AuthUser u) {
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"offeria-mes-donnees.json\"").body(service.export(u.id()));
    }

    /** Demande de suppression : le mot de passe est exigé pour éviter une suppression depuis une session laissée ouverte. */
    @PostMapping("/deletion")
    public Map<String, Object> requestDeletion(@Valid @RequestBody DeletionRequest r, @AuthenticationPrincipal AuthUser u) {
        var user = users.findById(u.id()).orElseThrow(() -> ApiException.notFound("Utilisateur"));
        if (!encoder.matches(r.password(), user.getPasswordHash())) throw ApiException.badRequest("Mot de passe incorrect.");
        LocalDateTime at = service.requestDeletion(u.id(), null);
        return Map.of("deletionDate", at.toString(), "graceDays", service.graceDays());
    }

    @DeleteMapping("/deletion")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@AuthenticationPrincipal AuthUser u) { service.cancelDeletion(u.id()); }
}
