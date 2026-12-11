package org.example.orderservice.adapters.out.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.example.orderservice.adapters.out.persistence.mapper.OutboxEventPersistenceMapper;
import org.example.orderservice.adapters.out.persistence.repository.SpringDataOutboxEventRepository;
import org.example.orderservice.application.port.out.OutboxEventRepository;
import org.example.orderservice.domain.enums.OutboxEventStatus;
import org.example.orderservice.domain.model.entity.OutboxEvent;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Primary
@RequiredArgsConstructor
public class OutboxEventPersistenceAdapter implements OutboxEventRepository {

    private final SpringDataOutboxEventRepository repository;

    @Override
    public void save(OutboxEvent event) {
        repository.save(OutboxEventPersistenceMapper.toJpa(event));
    }

    @Override
    public List<OutboxEvent> findByStatusInOrderByCreatedAtAsc(List<OutboxEventStatus> statuses, int limit) {
        return repository.findByStatusInOrderByCreatedAtAsc(statuses, PageRequest.of(0, limit)).stream()
                .map(OutboxEventPersistenceMapper::toDomain)
                .toList();
    }
}
