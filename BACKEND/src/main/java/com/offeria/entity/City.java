// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "cities")
public class City extends BaseEntity {

    @Column(name = "governorate_id", nullable = false)
    private Long governorateId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    public Long getGovernorateId() { return governorateId; }
    public void setGovernorateId(Long governorateId) { this.governorateId = governorateId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
