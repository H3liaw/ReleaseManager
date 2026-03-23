package com.releasemanager.repository;

import com.releasemanager.entity.ServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ServiceRepository extends JpaRepository<ServiceEntity, Long> {

    /** Look up a service by its unique name. */
    Optional<ServiceEntity> findByName(String name);
}
