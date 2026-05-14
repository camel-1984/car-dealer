package org.example.storageservice.adapters.in.web.contoller;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.storageservice.adapters.in.web.dto.Request.CreateCarRequest;
import org.example.storageservice.adapters.in.web.dto.Request.FilterCarRequest;
import org.example.storageservice.adapters.in.web.dto.Request.PatchCarRequest;
import org.example.storageservice.adapters.in.web.dto.Request.PutCarRequest;
import org.example.storageservice.adapters.in.web.dto.Response.CarResponse;
import org.example.storageservice.adapters.in.web.mapper.CarWebMapper;
import org.example.storageservice.application.dto.Command.CreateCarCommand;
import org.example.storageservice.application.dto.Command.FilterCarCommand;
import org.example.storageservice.application.dto.Command.PatchCarCommand;
import org.example.storageservice.application.dto.Command.PutCarCommand;
import org.example.storageservice.application.dto.Result.CarResult;
import org.example.storageservice.application.port.in.CarCatalogUseCase;
import org.example.storageservice.config.security.CurrentUserProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/cars")
@RequiredArgsConstructor
public class CarController {

    private final CarWebMapper carWebMapper;
    private final CarCatalogUseCase carCatalogUseCase;
    private final CurrentUserProvider currentUserProvider;

    @PostMapping
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'ADD_CAR')")
    @ResponseStatus(HttpStatus.CREATED)
    public CarResponse createCar(@Valid @RequestBody CreateCarRequest createCarRequest) {
        var actor = currentUserProvider.getCurrentUser();
        CreateCarCommand createCarCommand = carWebMapper.toCommand(createCarRequest);
        CarResult carResult = carCatalogUseCase.addCar(actor, createCarCommand);
        return carWebMapper.toResponse(carResult);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'VIEW_CAR')")
    public CarResponse getCar(@P("id") @PathVariable UUID id) {
        var actor = currentUserProvider.getCurrentUser();
        CarResult carResult = carCatalogUseCase.getCar(actor, id);
        return carWebMapper.toResponse(carResult);
    }

    @GetMapping
    @PreAuthorize("#request.isEmpty() ? " +
            "@permissionChecker.hasPermission(authentication, 'VIEW_CAR_LIST') : " +
            "@permissionChecker.hasPermission(authentication, 'VIEW_CAR_LIST_WITH_FILTER')")
    public List<CarResponse> getCarsInStock(@P("request") FilterCarRequest request) {
        var actor = currentUserProvider.getCurrentUser();

        if (request.isEmpty()) {
            return carWebMapper.toResponse(carCatalogUseCase.getCarsInStock(actor));
        }

        FilterCarCommand filterCarCommand = carWebMapper.toCommand(request);
        return carWebMapper.toResponse(carCatalogUseCase.getCarsInStockWithFilter(actor, filterCarCommand));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("'hard'.equalsIgnoreCase(#type) ? " +
            "@permissionChecker.hasPermission(authentication, 'HARD_DELETE_CAR') : " +
            "@permissionChecker.hasPermission(authentication, 'SOFT_DELETE_CAR')")
    public void deleteCar(@P("id") @PathVariable UUID id, @P("type") @RequestParam(defaultValue = "soft") String type) {
        var actor = currentUserProvider.getCurrentUser();

        if ("hard".equalsIgnoreCase(type)) {
            carCatalogUseCase.hardDeleteCarById(actor, id);
        } else {
            carCatalogUseCase.softDeleteCarById(actor, id);
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'EDIT_CAR')")
    public CarResponse putCar(@P("id") @PathVariable UUID id, @Valid @RequestBody PutCarRequest request) {
        var actor = currentUserProvider.getCurrentUser();
        PutCarCommand command = carWebMapper.toCommand(request);
        CarResult car = carCatalogUseCase.putCar(actor, id, command);
        return carWebMapper.toResponse(car);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'EDIT_CAR')")
    public CarResponse patchCar(@P("id") @PathVariable UUID id, @RequestBody PatchCarRequest request) {
        var actor = currentUserProvider.getCurrentUser();
        PatchCarCommand command = carWebMapper.toCommand(request);
        CarResult car = carCatalogUseCase.patchCar(actor, id, command);
        return carWebMapper.toResponse(car);
    }
}
