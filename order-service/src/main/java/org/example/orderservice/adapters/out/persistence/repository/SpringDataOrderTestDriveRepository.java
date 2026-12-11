package org.example.orderservice.adapters.out.persistence.repository;

import org.example.orderservice.adapters.out.persistence.entity.OrderTestDriveJpa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataOrderTestDriveRepository extends JpaRepository<OrderTestDriveJpa, UUID> {

    boolean existsByIdAndClientId(UUID id, UUID clientId);

    Optional<OrderTestDriveJpa> findByIdAndClientId(UUID id, UUID clientId);

    @Query("select distinct otd from OrderTestDriveJpa otd where otd.client.id = :clientId")
    List<OrderTestDriveJpa> findAllByClientId(@Param("clientId") UUID clientId);
}
