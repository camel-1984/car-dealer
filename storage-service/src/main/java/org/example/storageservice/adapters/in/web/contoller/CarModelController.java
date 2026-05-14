package org.example.storageservice.adapters.in.web.contoller;


import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.storageservice.adapters.in.web.dto.Request.CreateCarModelRequest;
import org.example.storageservice.adapters.in.web.dto.Response.CarModelResponse;
import org.example.storageservice.adapters.in.web.mapper.CarModelWebMapper;
import org.example.storageservice.application.port.in.CarModelUseCase;
import org.example.storageservice.config.security.CurrentUserProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/models")
@RequiredArgsConstructor
public class CarModelController {

    private final CarModelUseCase carModelUseCase;
    private final CarModelWebMapper carModelWebMapper;
    private final CurrentUserProvider currentUserProvider;

    @PostMapping
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'ADD_CAR_MODEL')")
    @ResponseStatus(HttpStatus.CREATED)
    public CarModelResponse createModel(@Valid @RequestBody CreateCarModelRequest request) {
        var command = carModelWebMapper.toCommand(request);
        var actor = currentUserProvider.getCurrentUser();
        var result = carModelUseCase.addCarModel(actor, command);
        return carModelWebMapper.toResponse(result);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'VIEW_CAR_MODEL')")
    public CarModelResponse getModel(@P("id") @PathVariable UUID id) {
        var actor = currentUserProvider.getCurrentUser();
        var result = carModelUseCase.getCarModel(actor, id);
        return carModelWebMapper.toResponse(result);
    }

    @GetMapping
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'VIEW_CAR_MODEL_LIST')")
    public List<CarModelResponse> getModels() {
        var actor = currentUserProvider.getCurrentUser();
        var result = carModelUseCase.listCarModels(actor);
        return carModelWebMapper.toResponse(result);
    }
}
