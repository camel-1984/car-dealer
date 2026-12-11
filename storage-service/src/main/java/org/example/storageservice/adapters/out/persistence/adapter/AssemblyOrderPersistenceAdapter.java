package org.example.storageservice.adapters.out.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.example.storageservice.adapters.out.persistence.entity.AssemblyOrderJpa;
import org.example.storageservice.adapters.out.persistence.mapper.AssemblyOrderPersistenceMapper;
import org.example.storageservice.adapters.out.persistence.repository.SpringDataAssemblyOrderRepository;
import org.example.storageservice.application.port.out.AssemblyOrderRepository;
import org.example.storageservice.domain.enums.SourceOrderType;
import org.example.storageservice.domain.exception.EntityNotFoundException;
import org.example.storageservice.domain.model.entity.AssemblyOrder;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Primary
@RequiredArgsConstructor
public class AssemblyOrderPersistenceAdapter implements AssemblyOrderRepository {

    private final SpringDataAssemblyOrderRepository repository;

    public AssemblyOrder save(AssemblyOrder order) {
        AssemblyOrderJpa saved = repository.save(AssemblyOrderPersistenceMapper.toJpa(order));
        return AssemblyOrderPersistenceMapper.toDomain(saved);
    }

    public Optional<AssemblyOrder> findById(UUID id){
        return repository.findByIdAndRemovedFalse(id).map(AssemblyOrderPersistenceMapper::toDomain);
    }

    @Override
    public Optional<AssemblyOrder> findBySourceOrderIdAndType(UUID sourceOrderId, SourceOrderType sourceOrderType) {
        return repository.findBySourceOrderIdAndSourceOrderTypeAndRemovedFalse(sourceOrderId, sourceOrderType)
                .map(AssemblyOrderPersistenceMapper::toDomain);
    }

    public List<AssemblyOrder> findAll(){
        return repository.findAllByRemovedFalse().stream().map(AssemblyOrderPersistenceMapper::toDomain).toList();
    }

    public void deleteById(UUID id) {
        var i = repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Entity not found"));
        i.markRemoved();
        repository.save(i);
    }
}
