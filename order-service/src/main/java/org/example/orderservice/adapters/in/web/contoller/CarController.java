package org.example.orderservice.adapters.in.web.contoller;

import lombok.RequiredArgsConstructor;
import org.example.orderservice.application.dto.Result.CarResult;
import org.example.orderservice.application.port.in.CarCatalogUseCase;
import org.example.orderservice.config.security.CurrentUserProvider;
import org.example.orderservice.domain.model.entity.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cars")
@RequiredArgsConstructor
public class CarController {

    private final CarCatalogUseCase carCatalogUseCase;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping
    public ResponseEntity<List<CarResult>> getAvailableCars() {
        User actor = currentUserProvider.getCurrentUser();
        return ResponseEntity.ok(carCatalogUseCase.getAvailableCars(actor));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CarResult> getCarById(@PathVariable UUID id) {
        User actor = currentUserProvider.getCurrentUser();
        return carCatalogUseCase.getCarById(actor, id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
