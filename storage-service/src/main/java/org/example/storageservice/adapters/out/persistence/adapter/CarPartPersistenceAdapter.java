package org.example.storageservice.adapters.out.persistence.adapter;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.adapters.out.persistence.mapper.CarPartPersistenceMapper;
import org.example.storageservice.adapters.out.persistence.repository.SpringDataCarPartRepository;
import org.example.storageservice.application.port.out.CarPartRepository;
import org.example.storageservice.domain.model.entity.CarPart;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Primary
public class CarPartPersistenceAdapter implements CarPartRepository {

    private final SpringDataCarPartRepository springDataCarPartRepository;

    public CarPartPersistenceAdapter(SpringDataCarPartRepository springDataCarPartRepository) {
        this.springDataCarPartRepository = springDataCarPartRepository;
    }

    @Override
    public void save(CarPart carPart) {
        springDataCarPartRepository.save(CarPartPersistenceMapper.toJpa(carPart));
    }

    @Override
    public Optional<CarPart> findById(UUID id) {
        return springDataCarPartRepository.findById(id).map(CarPartPersistenceMapper::toDomain);
    }

    @Override
    public List<CarPart> findAll() {
        return springDataCarPartRepository.findAll().stream().map(CarPartPersistenceMapper::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        springDataCarPartRepository.deleteById(id);
    }
}
