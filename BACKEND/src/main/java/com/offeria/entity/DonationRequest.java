// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.entity;

import jakarta.persistence.*;
import com.offeria.enums.DonationRequestStatus;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "donation_requests")
public class DonationRequest extends BaseEntity {

    @Column(name = "donation_id", nullable = false)
    private Long donationId;

    @Column(name = "requester_id", nullable = false)
    private Long requesterId;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "message")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private DonationRequestStatus status;

    public Long getDonationId() { return donationId; }
    public void setDonationId(Long donationId) { this.donationId = donationId; }
    public Long getRequesterId() { return requesterId; }
    public void setRequesterId(Long requesterId) { this.requesterId = requesterId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public DonationRequestStatus getStatus() { return status; }
    public void setStatus(DonationRequestStatus status) { this.status = status; }
}
