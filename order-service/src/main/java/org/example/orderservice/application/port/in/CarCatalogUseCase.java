package org.example.orderservice.application.port.in;

import org.example.orderservice.application.dto.Result.CarResult;
import org.example.orderservice.domain.model.entity.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CarCatalogUseCase {
    List<CarResult> getAvailableCars(User actor);
    Optional<CarResult> getCarById(User actor, UUID id);
}
