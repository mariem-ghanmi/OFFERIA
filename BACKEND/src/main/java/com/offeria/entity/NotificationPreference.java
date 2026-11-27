// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "notification_preferences")
public class NotificationPreference extends BaseEntity {

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "type", nullable = false, length = 50)
    private String type;

    @Column(name = "in_app", nullable = false)
    private Boolean inApp = Boolean.TRUE;

    @Column(name = "email", nullable = false)
    private Boolean email = Boolean.FALSE;

    @Column(name = "sms", nullable = false)
    private Boolean sms = Boolean.FALSE;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Boolean getInApp() { return inApp; }
    public void setInApp(Boolean inApp) { this.inApp = inApp; }
    public Boolean getEmail() { return email; }
    public void setEmail(Boolean email) { this.email = email; }
    public Boolean getSms() { return sms; }
    public void setSms(Boolean sms) { this.sms = sms; }
}
