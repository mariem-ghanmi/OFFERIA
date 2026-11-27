// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "loyalty_levels")
public class LoyaltyLevel extends BaseEntity {

    @Column(name = "name", nullable = false, length = 30)
    private String name;

    @Column(name = "min_lifetime_points", nullable = false)
    private Integer minLifetimePoints;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getMinLifetimePoints() { return minLifetimePoints; }
    public void setMinLifetimePoints(Integer minLifetimePoints) { this.minLifetimePoints = minLifetimePoints; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
}
