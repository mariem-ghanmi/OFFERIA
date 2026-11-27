package com.offeria.controller;

import com.offeria.entity.Payment;
import com.offeria.enums.PaymentStatus;
import com.offeria.repository.PaymentRepository;
import com.offeria.security.AuthUser;
import com.offeria.service.PaymentProvider;
import com.offeria.util.TokenUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Paiements : DÉMONSTRATION UNIQUEMENT. Aucun paiement réel n'est exécuté. */
@RestController
@RequestMapping("/api/payments")
@Tag(name = "Paiements (démo)")
public class PaymentController {
    public record PaymentRequest(@NotNull @DecimalMin("0.01") @DecimalMax("100000") BigDecimal amount, @Size(max = 40) String purposeType, Long purposeId) {}
    public record PaymentDto(Long id, BigDecimal amount, String currency, String provider, String status, boolean demo, String refCode, LocalDateTime createdAt) {}

    private final PaymentRepository repo;
    private final PaymentProvider provider;

    public PaymentController(PaymentRepository repo, PaymentProvider provider) {
        this.repo = repo;
        this.provider = provider;
    }

    @PostMapping("/demo")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentDto demo(@Valid @RequestBody PaymentRequest r, @AuthenticationPrincipal AuthUser u) {
        Payment p = new Payment();
        p.setUserId(u.id());
        p.setAmount(r.amount());
        p.setCurrency("TND");
        p.setPurposeType(r.purposeType());
        p.setPurposeId(r.purposeId());
        p.setRefCode("DEMO-" + TokenUtil.randomToken(8));
        p.setStatus(PaymentStatus.PENDING);
        return dto(repo.save(provider.charge(p)));
    }

    @GetMapping
    public List<PaymentDto> mine(@AuthenticationPrincipal AuthUser u) { return repo.findByUserIdOrderByCreatedAtDesc(u.id()).stream().map(PaymentController::dto).toList(); }

    static PaymentDto dto(Payment p) { return new PaymentDto(p.getId(), p.getAmount(), p.getCurrency(), p.getProvider(), p.getStatus().name(), Boolean.TRUE.equals(p.getDemo()), p.getRefCode(), p.getCreatedAt()); }
}
