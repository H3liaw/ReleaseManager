package com.releasemanager.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "service_version_snapshots",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_snapshot_sysver_service",
        columnNames = {"system_version_id", "service_id"}
    )
)
@Getter @Setter @NoArgsConstructor
public class ServiceVersionSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "system_version_id", nullable = false)
    private SystemVersion systemVersion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_id", nullable = false)
    private ServiceEntity service;

    @Column(name = "service_version_number", nullable = false)
    private Integer serviceVersionNumber;

    public ServiceVersionSnapshot(SystemVersion systemVersion,
                                  ServiceEntity service,
                                  Integer serviceVersionNumber) {
        this.systemVersion = systemVersion;
        this.service = service;
        this.serviceVersionNumber = serviceVersionNumber;
    }
}
