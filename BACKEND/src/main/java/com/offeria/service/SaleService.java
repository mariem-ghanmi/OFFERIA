package com.offeria.service;

import com.offeria.entity.*;
import com.offeria.enums.InventoryMovementType;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import com.offeria.util.TokenUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/** Ventes, dépenses agrégées et comptabilité simplifiée. Les montants sont calculés à partir des données enregistrées. */
@Service
public class SaleService {
    public record SaleInput(Long productId, Long serviceId, Long proClientId, Long buyerUserId, String customerName,
                            int quantity, BigDecimal unitPrice, LocalDateTime soldAt, String refCode, String note) {}
    public record MonthStat(String month, BigDecimal revenue, BigDecimal expenses) {}
    public record Summary(LocalDate from, LocalDate to, BigDecimal revenue, BigDecimal expenses, BigDecimal estimatedProfit,
                          long salesCount, long expensesCount, List<MonthStat> byMonth, String disclaimer) {}

    private final SaleRepository sales;
    private final ExpenseRepository expenses;
    private final ProductRepository products;
    private final ServiceListingRepository services;
    private final ProClientRepository clients;
    private final UserRepository users;
    private final Ownership ownership;
    private final InventoryService inventory;

    public SaleService(SaleRepository sales, ExpenseRepository expenses, ProductRepository products, ServiceListingRepository services,
                       ProClientRepository clients, UserRepository users, Ownership ownership, InventoryService inventory) {
        this.sales = sales;
        this.expenses = expenses;
        this.products = products;
        this.services = services;
        this.clients = clients;
        this.users = users;
        this.ownership = ownership;
        this.inventory = inventory;
    }

    @Transactional
    public Sale record(Long userId, SaleInput in) {
        Long profileId = ownership.requireProfileId(userId);
        if (in.quantity() < 1) throw ApiException.badRequest("La quantité doit être au moins 1.");
        if (in.unitPrice() == null || in.unitPrice().signum() < 0) throw ApiException.badRequest("Prix unitaire invalide.");
        if (in.productId() == null && in.serviceId() == null && (in.customerName() == null || in.customerName().isBlank()))
            throw ApiException.badRequest("Indiquez un produit, un service ou un libellé client.");
        if (in.productId() != null && !products.findById(in.productId()).map(p -> p.getOwnerId().equals(userId)).orElse(false))
            throw ApiException.notFound("Produit");
        if (in.serviceId() != null && !services.findById(in.serviceId()).map(s -> s.getOwnerId().equals(userId)).orElse(false))
            throw ApiException.notFound("Service");
        if (in.proClientId() != null && !clients.findById(in.proClientId()).map(c -> c.getProfileId().equals(profileId)).orElse(false))
            throw ApiException.notFound("Client");
        if (in.buyerUserId() != null && (in.buyerUserId().equals(userId) || !users.existsById(in.buyerUserId())))
            throw ApiException.badRequest("Acheteur invalide.");
        String ref = in.refCode() == null || in.refCode().isBlank() ? "SALE-" + TokenUtil.randomToken(9) : profileId + ":" + in.refCode().trim();
        if (sales.existsByRefCode(ref)) throw ApiException.conflict("Cette vente a déjà été enregistrée.");
        Sale s = new Sale();
        s.setProfileId(profileId);
        s.setProductId(in.productId());
        s.setServiceId(in.serviceId());
        s.setProClientId(in.proClientId());
        s.setBuyerUserId(in.buyerUserId());
        s.setCustomerName(in.customerName());
        s.setQuantity(in.quantity());
        s.setUnitPrice(in.unitPrice());
        s.setTotalAmount(in.unitPrice().multiply(BigDecimal.valueOf(in.quantity())));
        s.setSoldAt(in.soldAt() == null ? LocalDateTime.now() : in.soldAt());
        s.setRefCode(ref);
        s.setNote(in.note());
        s = sales.save(s);
        if (in.productId() != null) {
            inventory.move(userId, in.productId(), InventoryMovementType.OUT, in.quantity(), "Vente " + s.getId(), "sale-" + s.getId(), s.getId());
        }
        return s;
    }

    @Transactional(readOnly = true)
    public Summary summary(Long userId, LocalDate from, LocalDate to) {
        Long profileId = ownership.requireProfileId(userId);
        if (to.isBefore(from)) throw ApiException.badRequest("Période invalide.");
        List<Sale> ss = sales.findByProfileIdAndSoldAtBetween(profileId, from.atStartOfDay(), to.plusDays(1).atStartOfDay());
        List<Expense> es = expenses.findByProfileIdAndSpentOnBetween(profileId, from, to);
        BigDecimal rev = ss.stream().map(Sale::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal exp = es.stream().map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        TreeMap<String, BigDecimal[]> months = new TreeMap<>();
        for (Sale s : ss) {
            BigDecimal[] slot = months.computeIfAbsent(s.getSoldAt().toLocalDate().toString().substring(0, 7), k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            slot[0] = slot[0].add(s.getTotalAmount());
        }
        for (Expense e : es) {
            BigDecimal[] slot = months.computeIfAbsent(e.getSpentOn().toString().substring(0, 7), k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            slot[1] = slot[1].add(e.getAmount());
        }
        List<MonthStat> byMonth = months.entrySet().stream().map(en -> new MonthStat(en.getKey(), en.getValue()[0], en.getValue()[1])).toList();
        return new Summary(from, to, rev, exp, rev.subtract(exp), ss.size(), es.size(), byMonth,
                "Estimation indicative calculée à partir des ventes et dépenses saisies ; ce n'est pas un résultat comptable certifié.");
    }
}
