package org.example.storageservice.application.port.out;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.domain.model.entity.CarPart;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CarPartRepository {

    void save(CarPart carPart);

    Optional<CarPart> findById(UUID id);

    List<CarPart> findAll();

    void deleteById(UUID id);
}
