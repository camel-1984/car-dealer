package org.example.storageservice.application.port.in;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.application.dto.Command.CreateCarPartCommand;
import org.example.storageservice.application.dto.Result.CarPartResult;
import org.example.storageservice.domain.model.entity.User;

import java.util.List;
import java.util.UUID;

public interface PartCatalogUseCase {

    CarPartResult addCarPart(User actor, CreateCarPartCommand command);

    CarPartResult getCarPart(User actor, UUID id);

    List<CarPartResult> listCarParts(User actor);
}
