package com.offeria.service;

import com.offeria.entity.*;
import com.offeria.enums.InventoryMovementType;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gestion du stock. Règles : jamais de quantité négative ; disponibilité vérifiée avant sortie ; ligne de stock
 * verrouillée (verrou pessimiste) + colonne @Version (verrou optimiste) contre les mises à jour concurrentes ;
 * clé d'idempotence (refCode unique) pour éviter les doubles retraits ; chaque opération est journalisée.
 */
@Service
public class InventoryService {
    private final InventoryRepository inventories;
    private final InventoryMovementRepository movements;
    private final ProductRepository products;
    private final NotificationService notifications;

    public InventoryService(InventoryRepository inventories, InventoryMovementRepository movements, ProductRepository products,
                            NotificationService notifications) {
        this.inventories = inventories;
        this.movements = movements;
        this.products = products;
        this.notifications = notifications;
    }

    @Transactional
    public InventoryMovement move(Long userId, Long productId, InventoryMovementType type, int quantity, String reason, String idempotencyKey, Long saleId) {
        Product p = products.findById(productId).orElseThrow(() -> ApiException.notFound("Produit"));
        if (!p.getOwnerId().equals(userId)) throw ApiException.notFound("Produit");
        String ref = idempotencyKey == null || idempotencyKey.isBlank() ? null : productId + ":" + idempotencyKey.trim();
        if (ref != null) {
            var existing = movements.findByRefCode(ref);
            if (existing.isPresent()) return existing.get(); // même clé = même opération : aucun double retrait
        }
        Inventory inv = inventories.findByProductIdForUpdate(productId).orElseGet(() -> {
            Inventory n = new Inventory();
            n.setProductId(productId);
            n.setQuantity(p.getQuantity() == null ? 0 : p.getQuantity());
            return inventories.save(n);
        });
        int before = inv.getQuantity();
        int after;
        switch (type) {
            case IN -> {
                if (quantity <= 0) throw ApiException.badRequest("La quantité doit être positive.");
                after = before + quantity;
            }
            case OUT -> {
                if (quantity <= 0) throw ApiException.badRequest("La quantité doit être positive.");
                if (quantity > before) throw ApiException.conflict("Stock insuffisant (disponible : " + before + ").");
                after = before - quantity;
            }
            default -> {
                if (quantity < 0) throw ApiException.badRequest("La quantité ne peut pas être négative.");
                after = quantity;
            }
        }
        inv.setQuantity(after);
        inventories.save(inv);
        p.setQuantity(after);
        products.save(p);
        InventoryMovement m = new InventoryMovement();
        m.setProductId(productId);
        m.setType(type);
        m.setQuantity(quantity);
        m.setQuantityAfter(after);
        m.setReason(reason == null ? null : reason.substring(0, Math.min(200, reason.length())));
        m.setRefCode(ref);
        m.setSaleId(saleId);
        m.setCreatedBy(userId);
        m = movements.save(m);
        int threshold = inv.getLowStockThreshold() == null ? 0 : inv.getLowStockThreshold();
        if (threshold > 0 && after <= threshold && before > threshold) {
            notifications.notify(userId, NotificationType.STOCK_LOW, "Stock faible : " + p.getTitle(),
                    "Il reste " + after + " unité(s) (seuil : " + threshold + ").", "/pro/stock");
        }
        return m;
    }

    @Transactional
    public Inventory setThreshold(Long userId, Long productId, int threshold) {
        if (threshold < 0) throw ApiException.badRequest("Le seuil ne peut pas être négatif.");
        Product p = products.findById(productId).orElseThrow(() -> ApiException.notFound("Produit"));
        if (!p.getOwnerId().equals(userId)) throw ApiException.notFound("Produit");
        Inventory inv = inventories.findByProductIdForUpdate(productId).orElseThrow(() -> ApiException.notFound("Stock"));
        inv.setLowStockThreshold(threshold);
        return inventories.save(inv);
    }
}
