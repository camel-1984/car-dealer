package org.example.storageservice.application.service;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import jakarta.transaction.Transactional;
import org.example.storageservice.application.authorization.Authorization;
import org.example.storageservice.application.authorization.Permission;
import org.example.storageservice.application.dto.Command.CreateCarPartCommand;
import org.example.storageservice.application.dto.Result.CarPartResult;
import org.example.storageservice.application.mapper.CarPartApplicationMapper;
import org.example.storageservice.application.port.in.PartCatalogUseCase;
import org.example.storageservice.application.port.out.CarPartRepository;
import org.example.storageservice.domain.exception.EntityNotFoundException;
import org.example.storageservice.domain.model.entity.CarPart;
import org.example.storageservice.domain.model.entity.User;
import org.example.storageservice.domain.model.vo.CarPartType;
import org.example.storageservice.domain.model.vo.Money;
import org.springframework.stereotype.Service;

import java.util.Currency;
import java.util.List;
import java.util.UUID;

@Service
public class PartCatalogService implements PartCatalogUseCase {

    private final CarPartRepository carPartRepository;
    private final Authorization authorization;
    private final CarPartApplicationMapper carPartApplicationMapper;

    public PartCatalogService(CarPartRepository carPartRepository,
                              Authorization authorization,
                              CarPartApplicationMapper carPartApplicationMapper) {

        this.carPartRepository = carPartRepository;
        this.authorization = authorization;
        this.carPartApplicationMapper = carPartApplicationMapper;
    }

    @Transactional
    @Override
    public CarPartResult addCarPart(User actor, CreateCarPartCommand command) {
        authorization.require(actor, Permission.ADD_CAR_PART);
        CarPart carPart = CarPart.create(
                new CarPartType(command.partType()),
                command.name(),
                new Money(command.priceAmount(), Currency.getInstance(command.priceCurrency())),
                command.compatibleWith()
        );
        carPartRepository.save(carPart);
        return carPartApplicationMapper.toResult(carPart);
    }

    @Override
    public CarPartResult getCarPart(User actor, UUID id) {
        authorization.require(actor, Permission.VIEW_CAR_PART);
        CarPart carPart = carPartRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Car part with id " + id + " not found"));
        return carPartApplicationMapper.toResult(carPart);
    }

    @Override
    public List<CarPartResult> listCarParts(User actor) {
        authorization.require(actor, Permission.VIEW_CAR_PART_LIST);
        return carPartApplicationMapper.toResultList(carPartRepository.findAll());
    }

}
