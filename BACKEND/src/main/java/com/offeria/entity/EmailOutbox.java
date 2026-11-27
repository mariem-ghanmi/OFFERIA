// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.entity;

import jakarta.persistence.*;
import com.offeria.enums.EmailOutboxStatus;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "email_outbox")
public class EmailOutbox extends BaseEntity {

    @Column(name = "to_address", nullable = false, length = 190)
    private String toAddress;

    @Column(name = "subject", nullable = false, length = 200)
    private String subject;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "body")
    private String body;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private EmailOutboxStatus status;

    @Column(name = "error", length = 300)
    private String error;

    public String getToAddress() { return toAddress; }
    public void setToAddress(String toAddress) { this.toAddress = toAddress; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
    public EmailOutboxStatus getStatus() { return status; }
    public void setStatus(EmailOutboxStatus status) { this.status = status; }
    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
}
