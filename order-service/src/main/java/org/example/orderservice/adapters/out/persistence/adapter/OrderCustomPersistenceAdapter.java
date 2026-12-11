package org.example.orderservice.adapters.out.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.example.orderservice.adapters.out.persistence.entity.UserJpa;
import org.example.orderservice.adapters.out.persistence.mapper.OrderCustomPersistenceMapper;
import org.example.orderservice.adapters.out.persistence.repository.SpringDataOrderCustomRepository;
import org.example.orderservice.application.port.out.OrderCustomRepository;
import org.example.orderservice.domain.model.entity.OrderCustom;
import jakarta.persistence.EntityManager;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Primary
public class OrderCustomPersistenceAdapter implements OrderCustomRepository {

    private final SpringDataOrderCustomRepository springDataOrderCustomRepository;
    private final EntityManager entityManager;

    @Override
    public void save(OrderCustom order) {
        UserJpa clientJpa = entityManager.getReference(UserJpa.class, order.getClient().getId());
        UserJpa managerJpa = entityManager.getReference(UserJpa.class, order.getManager().getId());

        springDataOrderCustomRepository.save(OrderCustomPersistenceMapper.toJpa(
                order,
                clientJpa,
                managerJpa
        ));
    }

    @Override
    public Optional<OrderCustom> findById(UUID id) {
        return springDataOrderCustomRepository.findById(id).map(OrderCustomPersistenceMapper::toDomain);
    }

    @Override
    public Optional<OrderCustom> findByIdAndClientId(UUID id, UUID clientId) {
        return springDataOrderCustomRepository.findByIdAndClientId(id, clientId)
                .map(OrderCustomPersistenceMapper::toDomain);
    }

    @Override
    public List<OrderCustom> findAll() {
        return springDataOrderCustomRepository.findAll().stream()
                .map(OrderCustomPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<OrderCustom> findAllByClientId(UUID clientId) {
        return springDataOrderCustomRepository.findAllByClientId(clientId).stream()
                .map(OrderCustomPersistenceMapper::toDomain)
                .toList();
    }
}
