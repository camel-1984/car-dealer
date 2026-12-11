package org.example.storageservice.application.port.out;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.application.dto.Filter.CarFilter;
import org.example.storageservice.domain.model.entity.Car;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CarRepository {

    Car save(Car car);

    Optional<Car> findById(UUID id);

    List<Car> findAll();

    List<Car> findAllWithFilter(CarFilter filter);

    void softDeleteById(UUID id);

    void hardDeleteById(UUID id);
}
