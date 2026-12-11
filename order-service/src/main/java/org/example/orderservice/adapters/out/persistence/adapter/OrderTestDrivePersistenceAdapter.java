package org.example.orderservice.adapters.out.persistence.adapter;

import org.example.orderservice.adapters.out.persistence.entity.UserJpa;
import org.example.orderservice.adapters.out.persistence.mapper.OrderTestDrivePersistenceMapper;
import org.example.orderservice.adapters.out.persistence.repository.SpringDataOrderTestDriveRepository;
import org.example.orderservice.application.port.out.OrderTestDriveRepository;
import jakarta.persistence.EntityManager;
import org.example.orderservice.domain.model.entity.OrderTestDrive;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Primary
public class OrderTestDrivePersistenceAdapter implements OrderTestDriveRepository {

    private final SpringDataOrderTestDriveRepository springDataOrderTestDriveRepository;
    private final EntityManager entityManager;

    public OrderTestDrivePersistenceAdapter(
            SpringDataOrderTestDriveRepository springDataOrderTestDriveRepository,
            EntityManager entityManager
    ) {
        this.springDataOrderTestDriveRepository = springDataOrderTestDriveRepository;
        this.entityManager = entityManager;
    }

    @Override
    public void save(OrderTestDrive order) {
        UserJpa clientJpa = entityManager.getReference(UserJpa.class, order.getClient().getId());
        springDataOrderTestDriveRepository.save(OrderTestDrivePersistenceMapper.toJpa(order, clientJpa));
    }

    @Override
    public Optional<OrderTestDrive> findById(UUID id) {
        return springDataOrderTestDriveRepository.findById(id).map(OrderTestDrivePersistenceMapper::toDomain);
    }

    @Override
    public Optional<OrderTestDrive> findByIdAndClientId(UUID id, UUID clientId) {
        return springDataOrderTestDriveRepository.findByIdAndClientId(id, clientId)
                .map(OrderTestDrivePersistenceMapper::toDomain);
    }

    @Override
    public List<OrderTestDrive> findAll() {
        return springDataOrderTestDriveRepository.findAll().stream()
                .map(OrderTestDrivePersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<OrderTestDrive> findAllByClientId(UUID clientId) {
        return springDataOrderTestDriveRepository.findAllByClientId(clientId).stream()
                .map(OrderTestDrivePersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(UUID id) {
        springDataOrderTestDriveRepository.deleteById(id);
    }
}
