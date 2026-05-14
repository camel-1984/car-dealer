package org.example.orderservice.application.service;

import lombok.RequiredArgsConstructor;
import org.example.orderservice.application.authorization.Authorization;
import org.example.orderservice.application.authorization.Permission;
import org.example.orderservice.application.dto.Result.CarResult;
import org.example.orderservice.application.port.in.CarCatalogUseCase;
import org.example.orderservice.adapters.out.grpc.InventoryGrpcClient;
import org.example.orderservice.domain.model.entity.User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CarCatalogService implements CarCatalogUseCase {

    private final InventoryGrpcClient inventoryGrpcClient;
    private final Authorization authorization;

    @Override
    public List<CarResult> getAvailableCars(User actor) {
        authorization.require(actor, Permission.VIEW_CAR_LIST);
        return inventoryGrpcClient.getAvailableCars().stream()
                .map(this::mapToResult)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<CarResult> getCarById(User actor, UUID id) {
        authorization.require(actor, Permission.VIEW_CAR);
        return inventoryGrpcClient.getCarById(id.toString())
                .map(this::mapToResult);
    }

    private CarResult mapToResult(org.example.grpc.CarResponse car) {
        return new CarResult(
                UUID.fromString(car.getId()),
                car.getBrand(),
                car.getModelName(),
                car.getPrice(),
                car.getBody(),
                car.getFuel(),
                car.getEnginePower(),
                car.getEngineVolume(),
                car.getGearbox(),
                car.getDrive(),
                car.getColor(),
                car.getTestDriveAvailability()
        );
    }
}
