package org.example.orderservice.adapters.out.persistence.adapter;

import org.example.orderservice.adapters.out.persistence.entity.UserJpa;
import org.example.orderservice.adapters.out.persistence.mapper.OrderStockPersistenceMapper;
import org.example.orderservice.adapters.out.persistence.repository.SpringDataOrderStockRepository;
import org.example.orderservice.application.port.out.OrderStockRepository;
import jakarta.persistence.EntityManager;
import org.example.orderservice.domain.model.entity.OrderStock;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Primary
public class OrderStockPersistenceAdapter implements OrderStockRepository {

    private final SpringDataOrderStockRepository springDataOrderStockRepository;
    private final EntityManager entityManager;

    public OrderStockPersistenceAdapter(
            SpringDataOrderStockRepository springDataOrderStockRepository,
            EntityManager entityManager
    ) {
        this.springDataOrderStockRepository = springDataOrderStockRepository;
        this.entityManager = entityManager;
    }

    @Override
    public void save(OrderStock order) {
        UserJpa clientJpa = entityManager.getReference(UserJpa.class, order.getClient().getId());
        UserJpa managerJpa = entityManager.getReference(UserJpa.class, order.getManager().getId());

        springDataOrderStockRepository.save(OrderStockPersistenceMapper.toJpa(
                order,
                clientJpa,
                managerJpa
        ));
    }

    @Override
    public Optional<OrderStock> findById(UUID id) {
        return springDataOrderStockRepository.findById(id).map(OrderStockPersistenceMapper::toDomain);
    }

    @Override
    public Optional<OrderStock> findByIdAndClientId(UUID id, UUID clientId) {
        return springDataOrderStockRepository.findByIdAndClientId(id, clientId)
                .map(OrderStockPersistenceMapper::toDomain);
    }

    @Override
    public List<OrderStock> findAll() {
        return springDataOrderStockRepository.findAll().stream()
                .map(OrderStockPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<OrderStock> findAllByClientId(UUID clientId) {
        return springDataOrderStockRepository.findAllByClientId(clientId).stream()
                .map(OrderStockPersistenceMapper::toDomain)
                .toList();
    }
}
