package com.releasemanager.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "services")
@Getter @Setter @NoArgsConstructor
public class ServiceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Unique service name, e.g. "auth-service". */
    @Column(name = "name", nullable = false, unique = true, length = 255)
    private String name;

    public ServiceEntity(String name) {
        this.name = name;
    }
}
