package org.example.orderservice.application.service;

import org.example.orderservice.application.authorization.Authorization;
import org.example.orderservice.application.port.in.OutboxUseCase;
import org.example.orderservice.domain.enums.UserRole;
import org.example.orderservice.application.port.out.CarRepository;
import org.example.orderservice.application.port.out.UserRepository;
import org.example.orderservice.domain.exception.EntityNotFoundException;
import org.example.orderservice.domain.model.entity.User;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public abstract class OrderCarBase {

    protected final UserRepository userRepository;
    protected final CarRepository carRepository;
    protected final Authorization authorization;
    protected final OutboxUseCase outboxUseCase;

    public OrderCarBase(UserRepository userRepository, CarRepository carRepository, Authorization authorization
    , OutboxUseCase outboxUseCase) {
        this.authorization = authorization;
        this.userRepository = userRepository;
        this.carRepository = carRepository;
        this.outboxUseCase = outboxUseCase;
    }

    protected void ensureCarExists(UUID id) {
        if (!carRepository.existsById(id)) {
            throw new EntityNotFoundException("no car with id " + id);
        }
    }

    protected User getUser(UUID id) {
        return userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("no user" + id));
    }

    protected User pickAnyManager() {
        return userRepository.findAll().stream()
                .filter(u -> u.hasRole(UserRole.MANAGER))
                .findAny()
                .orElseThrow(() -> new EntityNotFoundException("No managers available"));
    }
}
