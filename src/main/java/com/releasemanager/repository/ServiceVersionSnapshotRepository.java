package com.releasemanager.repository;

import com.releasemanager.entity.ServiceEntity;
import com.releasemanager.entity.ServiceVersionSnapshot;
import com.releasemanager.entity.SystemVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceVersionSnapshotRepository extends JpaRepository<ServiceVersionSnapshot, Long> {

    List<ServiceVersionSnapshot> findBySystemVersion(SystemVersion systemVersion);

    Optional<ServiceVersionSnapshot> findBySystemVersionAndService(SystemVersion systemVersion,
                                                                    ServiceEntity service);

    /**
     * Copies all snapshots from the current system version into the new one, skipping
     * the service that just deployed (inserted separately by the caller).
     * One INSERT ... SELECT instead of N round-trips.
     */
    @Modifying
    @Query(value = """
            INSERT INTO service_version_snapshots
                (system_version_id, service_id, service_version_number)
            SELECT :newId, service_id, service_version_number
            FROM   service_version_snapshots
            WHERE  system_version_id = :currentId
            AND    service_id        != :excludeServiceId
            """, nativeQuery = true)
    void copySnapshotsExcluding(@Param("newId")            Long newSystemVersionId,
                                @Param("currentId")        Long currentSystemVersionId,
                                @Param("excludeServiceId") Long excludeServiceId);
}
