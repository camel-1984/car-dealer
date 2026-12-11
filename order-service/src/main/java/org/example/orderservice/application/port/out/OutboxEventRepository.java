package org.example.orderservice.application.port.out;

import org.example.orderservice.domain.enums.OutboxEventStatus;
import org.example.orderservice.domain.model.entity.OutboxEvent;

import java.util.List;

public interface OutboxEventRepository {

    void save(OutboxEvent event);

    List<OutboxEvent> findByStatusInOrderByCreatedAtAsc(List<OutboxEventStatus> statuses, int limit);
}
