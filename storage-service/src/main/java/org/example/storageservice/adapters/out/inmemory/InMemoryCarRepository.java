package org.example.storageservice.adapters.out.inmemory;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.application.dto.Filter.CarFilter;
import org.example.storageservice.domain.model.entity.Car;
import org.example.storageservice.application.port.out.CarRepository;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class InMemoryCarRepository implements CarRepository {

    private final Map<UUID, Car> storage = new HashMap<>();

    @Override
    public Car save(Car car) {
        Objects.requireNonNull(car, "Car cannot be null");
        storage.put(car.getId(), car);
        return car;
    }

    @Override
    public Optional<Car> findById(UUID id) {
        Objects.requireNonNull(id, "Car id cannot be null");
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Car> findAll() {
        return storage.values().stream().toList();
    }


    @Override
    public List<Car> findAllWithFilter(CarFilter filter) {
        return findAll();
    }

    @Override
    public void softDeleteById(UUID id) {
    }

    @Override
    public void hardDeleteById(UUID id){

    }
}

