// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "before_after_pairs")
public class BeforeAfterPair extends BaseEntity {

    @Column(name = "profile_id", nullable = false)
    private Long profileId;

    @Column(name = "project_id")
    private Long projectId;

    @Column(name = "before_file_id", nullable = false)
    private Long beforeFileId;

    @Column(name = "after_file_id", nullable = false)
    private Long afterFileId;

    @Column(name = "title", length = 200)
    private String title;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "description")
    private String description;

    @Column(name = "done_on")
    private LocalDate doneOn;

    @Column(name = "category_id")
    private Long categoryId;

    public Long getProfileId() { return profileId; }
    public void setProfileId(Long profileId) { this.profileId = profileId; }
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public Long getBeforeFileId() { return beforeFileId; }
    public void setBeforeFileId(Long beforeFileId) { this.beforeFileId = beforeFileId; }
    public Long getAfterFileId() { return afterFileId; }
    public void setAfterFileId(Long afterFileId) { this.afterFileId = afterFileId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getDoneOn() { return doneOn; }
    public void setDoneOn(LocalDate doneOn) { this.doneOn = doneOn; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
}
