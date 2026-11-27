// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.ExpenseRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class ExpenseCrudService extends CrudSupport<Expense, ExpenseInput, ExpenseResponse> {

    private static final EntityMeta META = new EntityMeta("Expense", "pro/expenses", false, false, EntityMeta.Owner.PROFILE, false, Set.of(), Set.of(), null, Set.of("profileId"), Set.of("spentOn"), Set.of("label"), Set.of("id", "createdAt", "updatedAt", "profileId", "label", "expenseCategory", "amount", "spentOn", "note"), 100);

    private final ExpenseRepository repo;
    private final Ownership ownership;

    public ExpenseCrudService(ExpenseRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<Expense>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<Expense, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<Expense> specRepo() { return repo; }
    @Override protected Expense newEntity() { return new Expense(); }

    @Override
    protected void apply(Expense e, ExpenseInput r, boolean creating) {
        e.setLabel(r.label());
        e.setExpenseCategory(r.expenseCategory());
        e.setAmount(r.amount());
        e.setSpentOn(r.spentOn());
        e.setNote(r.note());
    }

    @Override
    protected ExpenseResponse toResponse(Expense e, boolean full) {
        return new ExpenseResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getProfileId(), e.getLabel(), e.getExpenseCategory(), e.getAmount(), e.getSpentOn(), e.getNote());
    }

    @Override protected String ownerField() { return "profileId"; }
    @Override protected Long ownedValue(Long userId) { return ownership.profileIdOfUser(userId); }
    @Override protected Long ownerUserId(Expense e) { return ownership.ownerOfProfile(e.getProfileId()); }
    @Override protected void assignOwner(Expense e, Long userId) { e.setProfileId(ownership.requireProfileId(userId)); }
    @Override protected String statusOf(Expense e) { return null; }
    @Override protected void applyStatus(Expense e, String value) {  }
    @Override protected void countView(Long id) {  }
}
