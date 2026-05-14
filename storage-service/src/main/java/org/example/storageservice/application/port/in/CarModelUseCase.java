package org.example.storageservice.application.port.in;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.application.dto.Command.CreateCarModelCommand;
import org.example.storageservice.application.dto.Result.CarModelResult;
import org.example.storageservice.domain.model.entity.CarModel;
import org.example.storageservice.domain.model.entity.User;

import java.util.List;
import java.util.UUID;

public interface CarModelUseCase {

    CarModelResult addCarModel(User actor, CreateCarModelCommand command);

    CarModelResult getCarModel(User actor, UUID id);

    List<CarModelResult> listCarModels(User actor);

}
