package org.example.storageservice.application.service;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.storageservice.application.authorization.Authorization;
import org.example.storageservice.application.authorization.Permission;
import org.example.storageservice.application.dto.Command.CreateCarModelCommand;
import org.example.storageservice.application.dto.Result.CarModelResult;
import org.example.storageservice.application.mapper.CarModelApplicationMapper;
import org.example.storageservice.application.port.in.CarModelUseCase;
import org.example.storageservice.application.port.out.CarModelRepository;
import org.example.storageservice.application.port.out.CarPartRepository;
import org.example.storageservice.domain.exception.EntityNotFoundException;
import org.example.storageservice.domain.model.entity.CarModel;
import org.example.storageservice.domain.model.entity.CarPart;
import org.example.storageservice.domain.model.entity.User;
import org.example.storageservice.domain.model.vo.CarPartType;
import org.example.storageservice.domain.model.vo.Money;
import org.springframework.stereotype.Service;

import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CarModelService implements CarModelUseCase {

    private final CarModelRepository carModelRepository;
    private final CarPartRepository carPartRepository;

    private final Authorization authorization;
    private final CarModelApplicationMapper carModelApplicationMapper;

    @Transactional
    @Override
    public CarModelResult addCarModel(User actor, CreateCarModelCommand command) {
        authorization.require(actor, Permission.ADD_CAR_MODEL);

        Money money = new Money(command.priceAmount(), Currency.getInstance(command.priceCurrency()));

        HashMap<CarPartType, CarPart> parts = new HashMap<>();

        for (var v : command.baseParts().entrySet()) {
            CarPartType carPartType = new CarPartType(v.getKey());
            CarPart carPart = carPartRepository.findById(v.getValue()).orElseThrow(()
                    -> new EntityNotFoundException("no such part"));

            parts.put(carPartType, carPart);
        }


        CarModel carModel = CarModel.create(command.brand(),
                command.name(), money, parts);

        CarModel model = carModelRepository.save(carModel);
        return carModelApplicationMapper.toResult(model);
    }

    @Override
    public CarModelResult getCarModel(User actor, UUID id) {
        authorization.require(actor, Permission.VIEW_CAR_MODEL);
        CarModel model = carModelRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Car model with id " + id + " not found"));
        return carModelApplicationMapper.toResult(model);
    }

    @Override
    public List<CarModelResult> listCarModels(User actor) {
        authorization.require(actor, Permission.VIEW_CAR_MODEL_LIST);
        List<CarModel> modelList = carModelRepository.findAll();
        return carModelApplicationMapper.toResultList(modelList);
    }
}
