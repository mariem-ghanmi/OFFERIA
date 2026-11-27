// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.entity;

import jakarta.persistence.*;
import com.offeria.enums.ProfessionalProjectStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "professional_projects")
public class ProfessionalProject extends BaseEntity {

    @Column(name = "profile_id", nullable = false)
    private Long profileId;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "description")
    private String description;

    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "completed_on")
    private LocalDate completedOn;

    @Column(name = "price_indicative", precision = 12, scale = 2)
    private BigDecimal priceIndicative;

    @Column(name = "location", length = 200)
    private String location;

    @Column(name = "skills_used", length = 300)
    private String skillsUsed;

    @Column(name = "duration_days")
    private Integer durationDays;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "result_description")
    private String resultDescription;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private ProfessionalProjectStatus status = ProfessionalProjectStatus.PUBLISHED;

    @Column(name = "view_count", nullable = false)
    private Integer viewCount = 0;

    public Long getProfileId() { return profileId; }
    public void setProfileId(Long profileId) { this.profileId = profileId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public LocalDate getCompletedOn() { return completedOn; }
    public void setCompletedOn(LocalDate completedOn) { this.completedOn = completedOn; }
    public BigDecimal getPriceIndicative() { return priceIndicative; }
    public void setPriceIndicative(BigDecimal priceIndicative) { this.priceIndicative = priceIndicative; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getSkillsUsed() { return skillsUsed; }
    public void setSkillsUsed(String skillsUsed) { this.skillsUsed = skillsUsed; }
    public Integer getDurationDays() { return durationDays; }
    public void setDurationDays(Integer durationDays) { this.durationDays = durationDays; }
    public String getResultDescription() { return resultDescription; }
    public void setResultDescription(String resultDescription) { this.resultDescription = resultDescription; }
    public ProfessionalProjectStatus getStatus() { return status; }
    public void setStatus(ProfessionalProjectStatus status) { this.status = status; }
    public Integer getViewCount() { return viewCount; }
    public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }
}
