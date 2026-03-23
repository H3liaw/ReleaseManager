package com.releasemanager.repository;

import com.releasemanager.entity.SystemVersion;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SystemVersionRepository extends JpaRepository<SystemVersion, Long> {

    /**
     * Returns the highest (most recent) SystemVersion row with a pessimistic write lock
     * (SELECT ... FOR UPDATE). Prevents concurrent transactions from both reading the
     * same latest version and each trying to create version N+1, which would cause a
     * unique-constraint violation. All concurrent deploy calls are serialized here.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT sv FROM SystemVersion sv ORDER BY sv.versionNumber DESC LIMIT 1")
    Optional<SystemVersion> findLatestWithLock();

    /**
     * Look up a SystemVersion by its public-facing version number
     * (used by GET /services?systemVersion=<n>).
     */
    Optional<SystemVersion> findByVersionNumber(Integer versionNumber);
}
