package org.example.orderservice.adapters.out.persistence.repository;

import org.example.orderservice.adapters.out.persistence.entity.OrderStockJpa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataOrderStockRepository extends JpaRepository<OrderStockJpa, UUID> {

    boolean existsByIdAndClientId(UUID id, UUID clientId);

    Optional<OrderStockJpa> findByIdAndClientId(UUID id, UUID clientId);

    @Query("select distinct os from OrderStockJpa os where os.client.id = :clientId")
    List<OrderStockJpa> findAllByClientId(@Param("clientId") UUID clientId);
}
