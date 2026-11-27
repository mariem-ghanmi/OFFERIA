// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.entity;

import jakarta.persistence.*;
import com.offeria.enums.SecurityEventSeverity;

@Entity
@Table(name = "security_events")
public class SecurityEvent extends BaseEntity {

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "type", nullable = false, length = 60)
    private String type;

    @Column(name = "ip_address", length = 64)
    private String ipAddress;

    @Column(name = "user_agent", length = 300)
    private String userAgent;

    @Column(name = "detail", length = 500)
    private String detail;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 30)
    private SecurityEventSeverity severity = SecurityEventSeverity.INFO;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
    public SecurityEventSeverity getSeverity() { return severity; }
    public void setSeverity(SecurityEventSeverity severity) { this.severity = severity; }
}
