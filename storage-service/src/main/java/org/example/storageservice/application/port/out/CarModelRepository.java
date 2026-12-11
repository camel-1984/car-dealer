package org.example.storageservice.application.port.out;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.domain.model.entity.Car;
import org.example.storageservice.domain.model.entity.CarModel;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CarModelRepository {

    CarModel save(CarModel carModel);

    Optional<CarModel> findById(UUID id);

    List<CarModel> findAll();

    void softDeleteById(UUID id);

    void hardDeleteById(UUID id);
}

