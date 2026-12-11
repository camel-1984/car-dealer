package org.example.storageservice.adapters.out.persistence.repository;

import org.example.storageservice.adapters.out.persistence.entity.AssemblyOrderJpa;
import org.example.storageservice.domain.enums.SourceOrderType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataAssemblyOrderRepository extends JpaRepository<AssemblyOrderJpa, UUID> {

    Optional<AssemblyOrderJpa> findByIdAndRemovedFalse(UUID id);

    Optional<AssemblyOrderJpa> findBySourceOrderIdAndSourceOrderTypeAndRemovedFalse(
            UUID sourceOrderId,
            SourceOrderType sourceOrderType
    );

    List<AssemblyOrderJpa> findAllByRemovedFalse();
}
