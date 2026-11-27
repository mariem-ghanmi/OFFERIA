// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "governorates")
public class Governorate extends BaseEntity {

    @Column(name = "name", nullable = false, length = 80)
    private String name;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
