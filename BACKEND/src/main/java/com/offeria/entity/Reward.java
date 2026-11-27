// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "rewards")
public class Reward extends BaseEntity {

    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "description")
    private String description;

    @Column(name = "cost_points", nullable = false)
    private Integer costPoints;

    @Column(name = "stock", nullable = false)
    private Integer stock;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "conditions")
    private String conditions;

    @Column(name = "min_level", nullable = false, length = 30)
    private String minLevel = "BRONZE";

    @Column(name = "active", nullable = false)
    private Boolean active = Boolean.TRUE;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getCostPoints() { return costPoints; }
    public void setCostPoints(Integer costPoints) { this.costPoints = costPoints; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public String getConditions() { return conditions; }
    public void setConditions(String conditions) { this.conditions = conditions; }
    public String getMinLevel() { return minLevel; }
    public void setMinLevel(String minLevel) { this.minLevel = minLevel; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
