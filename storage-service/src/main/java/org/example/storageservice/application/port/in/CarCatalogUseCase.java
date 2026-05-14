package org.example.storageservice.application.port.in;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.application.dto.Command.FilterCarCommand;
import org.example.storageservice.application.dto.Command.CreateCarCommand;
import org.example.storageservice.application.dto.Command.PatchCarCommand;
import org.example.storageservice.application.dto.Command.PutCarCommand;
import org.example.storageservice.application.dto.Result.CarResult;
import org.example.storageservice.domain.model.entity.CarModel;
import org.example.storageservice.domain.model.entity.CarPart;
import org.example.storageservice.domain.model.entity.User;

import java.util.List;
import java.util.UUID;

public interface CarCatalogUseCase {

    CarResult addCar(User actor, CreateCarCommand request);

    CarResult getCar(User actor, UUID id);

    List<CarResult> getCarsInStock(User actor);

    List<CarResult> getCarsInStockWithFilter(User actor, FilterCarCommand filter);

    void softDeleteCarById(User actor, UUID id);

    void hardDeleteCarById(User actor, UUID id);

    CarResult putCar(User actor, UUID id, PutCarCommand command);

    CarResult patchCar(User actor, UUID id, PatchCarCommand command);

}

