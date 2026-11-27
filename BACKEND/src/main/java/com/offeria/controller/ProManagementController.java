package com.offeria.controller;

import com.offeria.dto.PageResponse;
import com.offeria.entity.*;
import com.offeria.enums.InventoryMovementType;
import com.offeria.repository.*;
import com.offeria.security.AuthUser;
import com.offeria.service.*;
import com.offeria.service.SaleService.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/pro")
@Tag(name = "Espace professionnel : stock, ventes, comptabilité")
public class ProManagementController {
    public record StockDto(Long productId, String title, Integer quantity, Integer lowStockThreshold, boolean low) {}
    public record MovementRequest(@NotNull InventoryMovementType type, @NotNull @Min(0) @Max(1000000) Integer quantity,
                                  @Size(max = 200) String reason, @Size(max = 60) String refCode) {}
    public record MovementDto(Long id, Long productId, String type, Integer quantity, Integer quantityAfter, String reason, LocalDateTime createdAt) {}
    public record ThresholdRequest(@NotNull @Min(0) Integer threshold) {}
    public record SaleRequest(Long productId, Long serviceId, Long proClientId, Long buyerUserId, @Size(max = 150) String customerName,
                              @NotNull @Min(1) Integer quantity, @NotNull @DecimalMin("0") BigDecimal unitPrice, LocalDateTime soldAt,
                              @Size(max = 60) String refCode, @Size(max = 2000) String note) {}
    public record SaleDto(Long id, Long productId, Long serviceId, Long proClientId, Long buyerUserId, String customerName, Integer quantity,
                          BigDecimal unitPrice, BigDecimal totalAmount, LocalDateTime soldAt, String note) {}

    private final InventoryService inventory;
    private final SaleService saleService;
    private final ProductRepository products;
    private final InventoryRepository inventories;
    private final InventoryMovementRepository movements;
    private final SaleRepository sales;
    private final Ownership ownership;

    public ProManagementController(InventoryService inventory, SaleService saleService, ProductRepository products,
                                   InventoryRepository inventories, InventoryMovementRepository movements, SaleRepository sales, Ownership ownership) {
        this.inventory = inventory;
        this.saleService = saleService;
        this.products = products;
        this.inventories = inventories;
        this.movements = movements;
        this.sales = sales;
        this.ownership = ownership;
    }

    @GetMapping("/stock")
    public PageResponse<StockDto> stock(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @AuthenticationPrincipal AuthUser u) {
        var p = products.findByOwnerId(u.id(), PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by("title")));
        Map<Long, Inventory> inv = inventories.findByProductIdIn(p.getContent().stream().map(Product::getId).toList()).stream()
                .collect(Collectors.toMap(Inventory::getProductId, x -> x));
        return PageResponse.of(p, pr -> {
            Inventory i = inv.get(pr.getId());
            int q = i == null ? pr.getQuantity() : i.getQuantity();
            int t = i == null || i.getLowStockThreshold() == null ? 0 : i.getLowStockThreshold();
            return new StockDto(pr.getId(), pr.getTitle(), q, t, t > 0 && q <= t);
        });
    }

    @PostMapping("/stock/{productId}/movements")
    @ResponseStatus(HttpStatus.CREATED)
    public MovementDto move(@PathVariable Long productId, @Valid @RequestBody MovementRequest r, @AuthenticationPrincipal AuthUser u) {
        return dto(inventory.move(u.id(), productId, r.type(), r.quantity(), r.reason(), r.refCode(), null));
    }

    @PutMapping("/stock/{productId}/threshold")
    public StockDto threshold(@PathVariable Long productId, @Valid @RequestBody ThresholdRequest r, @AuthenticationPrincipal AuthUser u) {
        Inventory i = inventory.setThreshold(u.id(), productId, r.threshold());
        Product p = products.findById(productId).orElseThrow();
        return new StockDto(productId, p.getTitle(), i.getQuantity(), i.getLowStockThreshold(), i.getLowStockThreshold() > 0 && i.getQuantity() <= i.getLowStockThreshold());
    }

    @GetMapping("/stock/{productId}/movements")
    public PageResponse<MovementDto> history(@PathVariable Long productId, @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "20") int size, @AuthenticationPrincipal AuthUser u) {
        if (!products.findById(productId).map(p -> p.getOwnerId().equals(u.id())).orElse(false)) throw com.offeria.exception.ApiException.notFound("Produit");
        var p = movements.findByProductId(productId, PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by(Sort.Direction.DESC, "createdAt", "id")));
        return PageResponse.of(p, this::dto);
    }

    @PostMapping("/sales")
    @ResponseStatus(HttpStatus.CREATED)
    public SaleDto sale(@Valid @RequestBody SaleRequest r, @AuthenticationPrincipal AuthUser u) {
        return dto(saleService.record(u.id(), new SaleInput(r.productId(), r.serviceId(), r.proClientId(), r.buyerUserId(), r.customerName(),
                r.quantity(), r.unitPrice(), r.soldAt(), r.refCode(), r.note())));
    }

    @GetMapping("/sales")
    public PageResponse<SaleDto> sales(@RequestParam(required = false) LocalDate from, @RequestParam(required = false) LocalDate to,
                                       @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @AuthenticationPrincipal AuthUser u) {
        Long pid = ownership.requireProfileId(u.id());
        LocalDate f = from == null ? LocalDate.of(2000, 1, 1) : from;
        LocalDate t = to == null ? LocalDate.now().plusDays(1) : to;
        var p = sales.findByProfileIdAndSoldAtBetween(pid, f.atStartOfDay(), t.plusDays(1).atStartOfDay(),
                PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by(Sort.Direction.DESC, "soldAt", "id")));
        return PageResponse.of(p, this::dto);
    }

    @GetMapping("/accounting")
    public Summary accounting(@RequestParam(required = false) LocalDate from, @RequestParam(required = false) LocalDate to, @AuthenticationPrincipal AuthUser u) {
        LocalDate t = to == null ? LocalDate.now() : to;
        LocalDate f = from == null ? t.withDayOfYear(1) : from;
        return saleService.summary(u.id(), f, t);
    }

    private MovementDto dto(InventoryMovement m) {
        return new MovementDto(m.getId(), m.getProductId(), m.getType().name(), m.getQuantity(), m.getQuantityAfter(), m.getReason(), m.getCreatedAt());
    }

    private SaleDto dto(Sale s) {
        return new SaleDto(s.getId(), s.getProductId(), s.getServiceId(), s.getProClientId(), s.getBuyerUserId(), s.getCustomerName(), s.getQuantity(),
                s.getUnitPrice(), s.getTotalAmount(), s.getSoldAt(), s.getNote());
    }
}
