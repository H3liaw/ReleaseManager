package com.releasemanager.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "system_versions")
@Getter @Setter @NoArgsConstructor
public class SystemVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Monotonically increasing number returned to clients. */
    @Column(name = "version_number", nullable = false, unique = true)
    private Integer versionNumber;

    /** Timestamp when this system version was created. */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public SystemVersion(Integer versionNumber, LocalDateTime createdAt) {
        this.versionNumber = versionNumber;
        this.createdAt = createdAt;
    }
}
