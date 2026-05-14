package org.example.storageservice.adapters.in.web.contoller;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.storageservice.adapters.in.web.dto.Request.CreateCarPartRequest;
import org.example.storageservice.adapters.in.web.dto.Response.CarPartResponse;
import org.example.storageservice.adapters.in.web.mapper.CarPartWebMapper;
import org.example.storageservice.application.port.in.PartCatalogUseCase;
import org.example.storageservice.config.security.CurrentUserProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/parts")
@RequiredArgsConstructor
public class CarPartController {

    private final PartCatalogUseCase partCatalogUseCase;
    private final CarPartWebMapper carPartWebMapper;
    private final CurrentUserProvider currentUserProvider;

    @PostMapping
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'ADD_CAR_PART')")
    @ResponseStatus(HttpStatus.CREATED)
    public CarPartResponse createPart(@Valid @RequestBody CreateCarPartRequest request) {
        var actor = currentUserProvider.getCurrentUser();
        return carPartWebMapper.toResponse(partCatalogUseCase.addCarPart(actor, carPartWebMapper.toCommand(request)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'VIEW_CAR_PART')")
    public CarPartResponse getPart(@P("id") @PathVariable UUID id) {
        var actor = currentUserProvider.getCurrentUser();
        return carPartWebMapper.toResponse(partCatalogUseCase.getCarPart(actor, id));
    }

    @GetMapping
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'VIEW_CAR_PART_LIST')")
    public List<CarPartResponse> listParts() {
        var actor = currentUserProvider.getCurrentUser();
        return carPartWebMapper.toResponse(partCatalogUseCase.listCarParts(actor));
    }
}
