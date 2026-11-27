// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.entity;

import jakarta.persistence.*;
import com.offeria.enums.LoyaltyTransactionType;

@Entity
@Table(name = "loyalty_transactions")
public class LoyaltyTransaction extends BaseEntity {

    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 30)
    private LoyaltyTransactionType type;

    @Column(name = "points", nullable = false)
    private Integer points;

    @Column(name = "reason", length = 200)
    private String reason;

    @Column(name = "source_type", nullable = false, length = 40)
    private String sourceType;

    @Column(name = "source_id", nullable = false, length = 80)
    private String sourceId;

    public Long getAccountId() { return accountId; }
    public void setAccountId(Long accountId) { this.accountId = accountId; }
    public LoyaltyTransactionType getType() { return type; }
    public void setType(LoyaltyTransactionType type) { this.type = type; }
    public Integer getPoints() { return points; }
    public void setPoints(Integer points) { this.points = points; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    public String getSourceId() { return sourceId; }
    public void setSourceId(String sourceId) { this.sourceId = sourceId; }
}
