package org.example.orderservice.adapters.out.persistence.repository;

import org.example.orderservice.adapters.out.persistence.entity.OrderCustomJpa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataOrderCustomRepository extends JpaRepository<OrderCustomJpa, UUID> {

    boolean existsByIdAndClientId(UUID id, UUID clientId);

    Optional<OrderCustomJpa> findByIdAndClientId(UUID id, UUID clientId);

    @Query("select distinct oc from OrderCustomJpa oc where oc.client.id = :clientId")
    List<OrderCustomJpa> findAllByClientId(@Param("clientId") UUID clientId);
}
