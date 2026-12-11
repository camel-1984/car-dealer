package org.example.storageservice.application.port.out;

import org.example.storageservice.domain.enums.SourceOrderType;
import org.example.storageservice.domain.model.entity.AssemblyOrder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssemblyOrderRepository {

    AssemblyOrder save(AssemblyOrder order);

    Optional<AssemblyOrder> findById(UUID id);

    Optional<AssemblyOrder> findBySourceOrderIdAndType(UUID sourceOrderId, SourceOrderType sourceOrderType);

    List<AssemblyOrder> findAll();

    void deleteById(UUID id);
}
