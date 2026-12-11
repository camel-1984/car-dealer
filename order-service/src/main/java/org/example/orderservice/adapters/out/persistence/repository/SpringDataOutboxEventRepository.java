package org.example.orderservice.adapters.out.persistence.repository;

import org.example.orderservice.adapters.out.persistence.entity.OutboxEventJpa;
import org.example.orderservice.domain.enums.OutboxEventStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface SpringDataOutboxEventRepository extends JpaRepository<OutboxEventJpa, UUID> {

    List<OutboxEventJpa> findByStatusInOrderByCreatedAtAsc(Collection<OutboxEventStatus> statuses, Pageable pageable);
}
