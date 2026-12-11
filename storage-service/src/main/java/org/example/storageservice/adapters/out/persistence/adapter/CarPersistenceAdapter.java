package org.example.storageservice.adapters.out.persistence.adapter;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.adapters.out.persistence.entity.CarJpa;
import org.example.storageservice.adapters.out.persistence.entity.CarModelJpa;
import org.example.storageservice.adapters.out.persistence.mapper.CarPersistenceMapper;
import org.example.storageservice.adapters.out.persistence.repository.SpringDataCarRepository;
import org.example.storageservice.adapters.out.persistence.specification.CarPersistenceSpecification;
import org.example.storageservice.application.dto.Filter.CarFilter;
import org.example.storageservice.application.port.out.CarRepository;
import org.example.storageservice.domain.exception.EntityNotFoundException;
import org.example.storageservice.domain.model.entity.Car;
import jakarta.persistence.EntityManager;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Primary
public class CarPersistenceAdapter implements CarRepository {

    private final SpringDataCarRepository springDataCarRepository;
    private final EntityManager entityManager;

    public CarPersistenceAdapter(SpringDataCarRepository springDataCarRepository,
                                 EntityManager entityManager){
        this.springDataCarRepository = springDataCarRepository;
        this.entityManager = entityManager;
    }

    @Override
    public Car save(Car car) {
        CarModelJpa modelJpa = entityManager.getReference(CarModelJpa.class, car.getModel().getId());
        springDataCarRepository.save(CarPersistenceMapper.toJpa(car, modelJpa));
        return car;
    }

    @Override
    public Optional<Car> findById(UUID id) {
        return springDataCarRepository.findByIdAndRemovedFalse(id).map(CarPersistenceMapper::toDomain);
    }

    @Override
    public List<Car> findAll() {
        return springDataCarRepository.findAllByRemovedFalse()
                .stream()
                .map(CarPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<Car> findAllWithFilter(CarFilter filter){
        Specification<CarJpa> specification = Specification.allOf(
                CarPersistenceSpecification.hasBrand(filter.brand()),
                CarPersistenceSpecification.hasModelId(filter.modelId()),
                CarPersistenceSpecification.priceGTOET(filter.priceAmountMin()),
                CarPersistenceSpecification.priceLTOET(filter.priceAmountMax()),
                CarPersistenceSpecification.hasExactParts(filter.parts())
        ).and((root, query, cb) -> {
            query.distinct(true);
            return cb.conjunction();
        });

        return springDataCarRepository.findAll(specification).stream().
                map(CarPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public void softDeleteById(UUID id) {
        CarJpa carJpaEntity = springDataCarRepository.
                findById(id).orElseThrow(() -> new
                        EntityNotFoundException("no such car" + id));
        carJpaEntity.detachAllParts();
        carJpaEntity.markRemoved();
        springDataCarRepository.save(carJpaEntity);
    }

    @Override
    public void hardDeleteById(UUID id){
        CarJpa carJpa = springDataCarRepository.findById(id).orElseThrow(()
        -> new EntityNotFoundException("no"));

        springDataCarRepository.delete(carJpa);
    }
}
