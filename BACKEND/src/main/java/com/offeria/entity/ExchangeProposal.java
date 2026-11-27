// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.entity;

import jakarta.persistence.*;
import com.offeria.enums.ExchangeProposalStatus;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "exchange_proposals")
public class ExchangeProposal extends BaseEntity {

    @Column(name = "exchange_id", nullable = false)
    private Long exchangeId;

    @Column(name = "proposer_id", nullable = false)
    private Long proposerId;

    @Column(name = "proposed_product_id", nullable = false)
    private Long proposedProductId;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "message")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private ExchangeProposalStatus status;

    public Long getExchangeId() { return exchangeId; }
    public void setExchangeId(Long exchangeId) { this.exchangeId = exchangeId; }
    public Long getProposerId() { return proposerId; }
    public void setProposerId(Long proposerId) { this.proposerId = proposerId; }
    public Long getProposedProductId() { return proposedProductId; }
    public void setProposedProductId(Long proposedProductId) { this.proposedProductId = proposedProductId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public ExchangeProposalStatus getStatus() { return status; }
    public void setStatus(ExchangeProposalStatus status) { this.status = status; }
}
