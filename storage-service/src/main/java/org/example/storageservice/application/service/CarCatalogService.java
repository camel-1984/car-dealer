package org.example.storageservice.application.service;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.storageservice.application.authorization.Authorization;
import org.example.storageservice.application.dto.Command.FilterCarCommand;
import org.example.storageservice.application.authorization.Permission;
import org.example.storageservice.application.dto.Command.CreateCarCommand;
import org.example.storageservice.application.dto.Command.PatchCarCommand;
import org.example.storageservice.application.dto.Command.PutCarCommand;
import org.example.storageservice.application.dto.Result.CarResult;
import org.example.storageservice.application.mapper.CarApplicationMapper;
import org.example.storageservice.application.mapper.CarFilterMapper;
import org.example.storageservice.application.port.in.CarCatalogUseCase;
import org.example.storageservice.application.port.out.CarModelRepository;
import org.example.storageservice.application.port.out.CarPartRepository;
import org.example.storageservice.application.port.out.CarRepository;
import org.example.storageservice.domain.exception.EntityNotFoundException;
import org.example.storageservice.domain.model.entity.Car;
import org.example.storageservice.domain.model.entity.CarModel;
import org.example.storageservice.domain.model.entity.CarPart;
import org.example.storageservice.domain.model.entity.User;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CarCatalogService implements CarCatalogUseCase {

    private final CarRepository carRepository;
    private final CarModelRepository carModelRepository;
    private final CarPartRepository carPartRepository;

    private final CarApplicationMapper carApplicationMapper;
    private final CarFilterMapper carFilterMapper;
    private final Authorization authorization;

    @Override
    @Transactional
    public CarResult addCar(User actor, CreateCarCommand command) {
        authorization.require(actor, Permission.ADD_CAR);

        CarModel carModel = carModelRepository.findById(command.modelId()).orElseThrow(()
        -> new EntityNotFoundException("no such model"));

        Money price = new Money(command.priceAmount(), Currency.getInstance(command.priceCurrency()));

        HashMap<CarPartType, CarPart> parts = new HashMap<>();

        for (var v : command.parts().entrySet()) {
            CarPartType carPartType = new CarPartType(v.getKey());
            CarPart carPart = carPartRepository.findById(v.getValue()).orElseThrow(()
            -> new EntityNotFoundException("no such part"));

            parts.put(carPartType, carPart);
        }

        Car car = Car.create(
                carModel,
                price,
                command.body(),
                command.fuel(),
                new EnginePower(command.enginePower()),
                new EngineVolume(command.engineVolume()),
                command.gearBox(),
                command.drive(),
                new Color(command.color()),
                command.testDriveAvailability(),
                new HashMap<>(parts)
        );

        Car savedCar = carRepository.save(car);

        return carApplicationMapper.toResult(savedCar);
    }

    @Override
    public CarResult getCar(User actor, UUID id) {
        authorization.require(actor, Permission.VIEW_CAR);
        Car car = carRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Car with id " + id + " not found"));
        return carApplicationMapper.toResult(car);
    }

    @Override
    public List<CarResult> getCarsInStock(User actor) {
        authorization.require(actor, Permission.VIEW_CAR_LIST);
        List<Car> carList = carRepository.findAll();
        return carApplicationMapper.toResultList(carList);
    }

    @Override
    public List<CarResult> getCarsInStockWithFilter(User actor, FilterCarCommand filterCommand) {
        authorization.require(actor, Permission.VIEW_CAR_LIST_WITH_FILTER);
        List<Car> carList = carRepository.findAllWithFilter(carFilterMapper.toFilter(filterCommand));

        return carApplicationMapper.toResultList(carList);
    }

    @Override
    @Transactional
    public void softDeleteCarById(User actor, UUID id){
        authorization.require(actor, Permission.SOFT_DELETE_CAR);
        carRepository.softDeleteById(id);
    }

    @Override
    @Transactional
    public void hardDeleteCarById(User actor, UUID id){
        authorization.require(actor, Permission.HARD_DELETE_CAR);
        carRepository.hardDeleteById(id);
    }

    @Override
    @Transactional
    public CarResult putCar(User actor, UUID id, PutCarCommand command) {
        authorization.require(actor, Permission.EDIT_CAR);

        CarModel carModel = carModelRepository.findById(command.modelId()).orElseThrow(()
                -> new EntityNotFoundException("no such model"));

        Money price = new Money(command.priceAmount(), Currency.getInstance(command.priceCurrency()));

        HashMap<CarPartType, CarPart> parts = new HashMap<>();

        for (var v : command.parts().entrySet()) {
            CarPartType carPartType = new CarPartType(v.getKey());
            CarPart carPart = carPartRepository.findById(v.getValue()).orElseThrow(()
                    -> new EntityNotFoundException("no such part"));

            parts.put(carPartType, carPart);
        }

        Car car = new Car(id,
                carModel,
                price,
                command.body(),
                command.fuel(),
                new EnginePower(command.enginePower()),
                new EngineVolume(command.engineVolume()),
                command.gearBox(),
                command.drive(),
                new Color(command.color()),
                command.testDriveAvailability(),
                new HashMap<>(parts)
        );

        Car savedCar = carRepository.save(car);

        return carApplicationMapper.toResult(savedCar);
    }

    @Override
    @Transactional
    public CarResult patchCar(User actor, UUID id, PatchCarCommand command) {
        authorization.require(actor, Permission.EDIT_CAR);

        Car car = carRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("no car"));

        if (command.modelId() != null) {
            CarModel carModel = carModelRepository.findById(command.modelId()).orElseThrow(()
                    -> new EntityNotFoundException("no such model"));
            car.changeModel(carModel);
        }

        if (command.priceAmount() != null && command.priceCurrency() != null) {
            Money price = new Money(command.priceAmount(), Currency.getInstance(command.priceCurrency()));
            car.changePrice(price);
        }

        if (command.parts() != null) {
            HashMap<CarPartType, CarPart> parts = new HashMap<>();

            for (var v : command.parts().entrySet()) {
                CarPartType carPartType = new CarPartType(v.getKey());
                CarPart carPart = carPartRepository.findById(v.getValue()).orElseThrow(()
                        -> new EntityNotFoundException("no such part"));

                parts.put(carPartType, carPart);
            }
            car.changeParts(parts);
        }

        if (command.body() != null) {
            car.changeBody(command.body());
        }

        if (command.fuel() != null) {
            car.changeFuel(command.fuel());
        }

        if (command.enginePower() != null) {
            car.changeEnginePower(new EnginePower(command.enginePower()));
        }

        if (command.engineVolume() != null) {
            car.changeEngineVolume(new EngineVolume(command.engineVolume()));
        }

        if (command.gearBox() != null) {
            car.changeGearbox(command.gearBox());
        }

        if (command.drive() != null) {
            car.changeDrive(command.drive());
        }

        if (command.color() != null) {
            car.changeColor(new Color(command.color()));
        }

        if (command.testDriveAvailability() != null) {
            car.changeTestDriveAvailability(command.testDriveAvailability());
        }

        Car savedCar = carRepository.save(car);

        return carApplicationMapper.toResult(savedCar);
    }
}
