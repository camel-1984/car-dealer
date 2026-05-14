package org.example.orderservice.application.service;

import jakarta.transaction.Transactional;
import org.example.orderservice.application.authorization.Authorization;
import org.example.orderservice.application.authorization.OrderSecurityRules;
import org.example.orderservice.application.authorization.Permission;
import org.example.orderservice.application.dto.Command.CreateOrderTestDriveCommand;
import org.example.orderservice.application.dto.Result.OrderTestDriveResult;
import org.example.orderservice.application.mapper.OrderTestDriveApplicationMapper;
import org.example.orderservice.application.port.in.OrderTestDriveUseCase;
import org.example.orderservice.application.port.out.CarRepository;
import org.example.orderservice.application.port.out.OrderTestDriveRepository;
import org.example.orderservice.application.port.out.UserRepository;
import org.example.orderservice.domain.enums.TestDriveAvailability;
import org.example.orderservice.domain.exception.DomainValidationException;
import org.example.orderservice.domain.exception.EntityNotFoundException;
import org.example.orderservice.domain.model.entity.OrderTestDrive;
import org.example.orderservice.domain.model.entity.User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class OrderTestDriveService implements OrderTestDriveUseCase {

    private final OrderTestDriveRepository orderTestDriveRepository;
    private final UserRepository userRepository;
    private final CarRepository carRepository;
    private final OrderTestDriveApplicationMapper orderTestDriveApplicationMapper;
    private final Authorization authorization;

    public OrderTestDriveService(OrderTestDriveRepository orderTestDriveRepository,
                                 UserRepository userRepository,
                                 CarRepository carRepository,
                                 OrderTestDriveApplicationMapper orderTestDriveApplicationMapper,
                                 Authorization authorization) {

        this.authorization = authorization;
        this.orderTestDriveRepository = orderTestDriveRepository;
        this.userRepository = userRepository;
        this.carRepository = carRepository;
        this.orderTestDriveApplicationMapper = orderTestDriveApplicationMapper;
    }

    @Transactional
    @Override
    public OrderTestDriveResult createTestDriveOrder(User actor, CreateOrderTestDriveCommand command) {
        userRepository.findById(actor.getId())
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + actor.getId()));
        TestDriveAvailability availability = carRepository.findTestDriveAvailabilityById(command.carId())
                .orElseThrow(() -> new EntityNotFoundException("Car not found: " + command.carId()));

        authorization.require(actor, Permission.CREATE_ORDER_TEST_DRIVE);
        if (Objects.equals(availability, TestDriveAvailability.NOT_AVAILABLE)) {
            throw new DomainValidationException("Car is not available for test drive: " + command.carId());
        }
        OrderTestDrive newOrder = OrderTestDrive.create(actor, command.carId(), command.testDriveDateTime());
        orderTestDriveRepository.save(newOrder);
        return orderTestDriveApplicationMapper.toResult(newOrder);
    }

    @Override
    public OrderTestDriveResult getTestDriveOrderById(User actor, UUID orderId){
        authorization.require(actor, Permission.VIEW_ORDER_TEST_DRIVE);
        OrderTestDrive order = OrderSecurityRules.canAccessAllOrders(actor)
                ? orderTestDriveRepository.findById(orderId)
                        .orElseThrow(() -> new EntityNotFoundException("no such order"))
                : orderTestDriveRepository.findByIdAndClientId(orderId, actor.getId())
                        .orElseThrow(() -> new EntityNotFoundException("no such order"));
        return orderTestDriveApplicationMapper.toResult(order);

    }

    @Override
    public List<OrderTestDriveResult> listTestDriveOrders(User user) {
        authorization.require(user, Permission.VIEW_ORDER_TEST_DRIVE);
        List<OrderTestDrive> orders = OrderSecurityRules.canAccessAllOrders(user)
                ? orderTestDriveRepository.findAll()
                : orderTestDriveRepository.findAllByClientId(user.getId());
        return orderTestDriveApplicationMapper.toResultList(orders);
    }

    @Transactional
    @Override
    public void cancelTestDriveOrder(User actor, UUID orderId) {
        authorization.require(actor, Permission.REMOVE_TEST_DRIVE_ORDER);
        OrderTestDrive order = orderTestDriveRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("no such order"));
        OrderSecurityRules.requireCanCancelOwnedOrder(actor, order.getClient().getId());
        orderTestDriveRepository.deleteById(orderId);
    }

}
