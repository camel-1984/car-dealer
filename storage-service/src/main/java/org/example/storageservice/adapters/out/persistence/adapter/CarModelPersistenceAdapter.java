package org.example.storageservice.adapters.out.persistence.adapter;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.adapters.out.persistence.mapper.CarModelPersistenceMapper;
import org.example.storageservice.adapters.out.persistence.repository.SpringDataCarModelRepository;
import org.example.storageservice.application.port.out.CarModelRepository;
import org.example.storageservice.domain.model.entity.CarModel;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Primary
public class CarModelPersistenceAdapter implements CarModelRepository {

    private final SpringDataCarModelRepository repository;

    public CarModelPersistenceAdapter(SpringDataCarModelRepository repository) {
        this.repository = repository;
    }

    @Override
    public CarModel save(CarModel carModel) {
        repository.save(CarModelPersistenceMapper.toJpa(carModel));
        return carModel;
    }

    @Override
    public Optional<CarModel> findById(UUID id) {
        return repository.findById(id).map(CarModelPersistenceMapper::toDomain);
    }

    @Override
    public List<CarModel> findAll() {
        return repository.findAll().stream().map(CarModelPersistenceMapper::toDomain).toList();
    }

    @Override
    public void softDeleteById(UUID id) {
        var carModelJpa = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Car not found with id: " + id));
        carModelJpa.detachAllParts();
        carModelJpa.markRemoved();
        repository.save(carModelJpa);
    }

    @Override
    public void hardDeleteById(UUID id) {
        var carModelJpa = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Car not found with id: " + id));

        repository.delete(carModelJpa);
    }
}
