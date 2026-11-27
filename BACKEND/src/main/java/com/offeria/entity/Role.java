package com.offeria.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "roles")
public class Role extends BaseEntity {
    @Column(name = "name", nullable = false, length = 30)
    private String name;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
