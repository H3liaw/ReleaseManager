package com.releasemanager.service;

import com.releasemanager.dto.ServiceVersionDto;
import com.releasemanager.entity.ServiceEntity;
import com.releasemanager.entity.ServiceVersionSnapshot;
import com.releasemanager.entity.SystemVersion;
import com.releasemanager.repository.ServiceRepository;
import com.releasemanager.repository.ServiceVersionSnapshotRepository;
import com.releasemanager.repository.SystemVersionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class ReleaseManagerService {

    private final ServiceRepository serviceRepo;
    private final SystemVersionRepository systemVersionRepo;
    private final ServiceVersionSnapshotRepository snapshotRepo;

    public ReleaseManagerService(ServiceRepository serviceRepo,
                                  SystemVersionRepository systemVersionRepo,
                                  ServiceVersionSnapshotRepository snapshotRepo) {
        this.serviceRepo = serviceRepo;
        this.systemVersionRepo = systemVersionRepo;
        this.snapshotRepo = snapshotRepo;
    }

    @Transactional
    public int deploy(String serviceName, int serviceVersionNumber) {

        ServiceEntity service = serviceRepo.findByName(serviceName)
                .orElseGet(() -> serviceRepo.save(new ServiceEntity(serviceName)));

        Optional<SystemVersion> latestOpt = systemVersionRepo.findLatestWithLock();

        if (latestOpt.isEmpty()) {
            SystemVersion first = systemVersionRepo.save(
                    new SystemVersion(1, LocalDateTime.now()));
            snapshotRepo.save(new ServiceVersionSnapshot(first, service, serviceVersionNumber));
            return 1;
        }

        SystemVersion current = latestOpt.get();

        Optional<ServiceVersionSnapshot> existingSnapshot =
                snapshotRepo.findBySystemVersionAndService(current, service);

        boolean versionUnchanged = existingSnapshot.isPresent()
                && existingSnapshot.get().getServiceVersionNumber() == serviceVersionNumber;

        if (versionUnchanged) {
            return current.getVersionNumber();
        }

        int newVersionNumber = current.getVersionNumber() + 1;
        SystemVersion newSysVersion = systemVersionRepo.save(
                new SystemVersion(newVersionNumber, LocalDateTime.now()));

        snapshotRepo.copySnapshotsExcluding(
                newSysVersion.getId(), current.getId(), service.getId());

        snapshotRepo.save(new ServiceVersionSnapshot(newSysVersion, service, serviceVersionNumber));

        return newVersionNumber;
    }

    @Transactional(readOnly = true)
    public List<ServiceVersionDto> getServicesForVersion(int systemVersion) {

        SystemVersion sv = systemVersionRepo.findByVersionNumber(systemVersion)
                .orElseThrow(() -> new NoSuchElementException(
                        "SystemVersion " + systemVersion + " not found."));

        return snapshotRepo.findBySystemVersion(sv)
                .stream()
                .map(snap -> new ServiceVersionDto(
                        snap.getService().getName(),
                        snap.getServiceVersionNumber()))
                .toList();
    }
}
