package org.example.orderservice.application.service;

import jakarta.transaction.Transactional;
import org.example.orderservice.application.authorization.Authorization;
import org.example.orderservice.application.authorization.OrderSecurityRules;
import org.example.orderservice.application.authorization.Permission;
import org.example.orderservice.application.dto.Command.CreateOrderCustomCommand;
import org.example.orderservice.application.dto.Result.OrderCustomResult;
import org.example.orderservice.application.mapper.OrderCustomApplicationMapper;
import org.example.orderservice.application.port.in.OutboxUseCase;
import org.example.orderservice.domain.enums.OrderCustomStatus;
import org.example.orderservice.domain.enums.UserRole;
import org.example.orderservice.domain.exception.AuthorizationFailedException;
import org.example.orderservice.application.port.in.OrderCustomUseCase;
import org.example.orderservice.application.port.out.CarModelRepository;
import org.example.orderservice.application.port.out.CarPartRepository;
import org.example.orderservice.application.port.out.CarRepository;
import org.example.orderservice.application.port.out.OrderCustomRepository;
import org.example.orderservice.application.port.out.UserRepository;
import org.example.orderservice.domain.exception.EntityNotFoundException;
import org.example.orderservice.domain.model.entity.OrderCustom;
import org.example.orderservice.domain.model.entity.User;
import org.example.orderservice.domain.model.vo.CarConfiguration;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class OrderCustomService extends OrderCarBase implements OrderCustomUseCase {

    private final OrderCustomRepository orderCustomRepository;
    private final CarModelRepository carModelRepository;
    private final CarPartRepository carPartRepository;
    private final OrderCustomApplicationMapper orderCustomApplicationMapper;

    public OrderCustomService(UserRepository userRepository,
                        CarRepository carRepository, Authorization authorization,
                        OrderCustomRepository orderCustomRepository,
                        CarModelRepository carModelRepository,
                        CarPartRepository carPartRepository,
                        OrderCustomApplicationMapper orderCustomApplicationMapper, OutboxUseCase outboxUseCase) {
        super(userRepository, carRepository, authorization, outboxUseCase);
        this.orderCustomRepository = orderCustomRepository;
        this.carModelRepository = carModelRepository;
        this.carPartRepository = carPartRepository;
        this.orderCustomApplicationMapper = orderCustomApplicationMapper;
    }

    @Transactional
    @Override
    public OrderCustomResult createCustomOrder(User actor, CreateOrderCustomCommand command) {
        getUser(actor.getId());
        if (!actor.hasRole(UserRole.USER)) {
            throw new AuthorizationFailedException("Must be a user");
        }
        authorization.require(actor, Permission.CREATE_ORDER_CUSTOM);
        var manager = pickAnyManager();

        if (!carModelRepository.existsById(command.modelId())) {
            throw new EntityNotFoundException("no such model");
        }

        for (var entry : command.selectedParts().entrySet()) {
            if (!carPartRepository.existsById(entry.getValue())) {
                throw new EntityNotFoundException("no such part");
            }
        }

        CarConfiguration configuration = new CarConfiguration(command.modelId(), command.selectedParts());

        var order = OrderCustom.create(actor, manager, configuration, OrderCustomStatus.CREATED);
        orderCustomRepository.save(order);
        return orderCustomApplicationMapper.toResult(order);
    }

    @Transactional
    @Override
    public OrderCustomResult getCustomOrderById(User actor, UUID orderId) {
        authorization.require(actor, Permission.VIEW_ORDER_CUSTOM);
        OrderCustom order = OrderSecurityRules.canAccessAllOrders(actor)
                ? orderCustomRepository.findById(orderId)
                        .orElseThrow(() -> new EntityNotFoundException("no such order"))
                : orderCustomRepository.findByIdAndClientId(orderId, actor.getId())
                        .orElseThrow(() -> new EntityNotFoundException("no such order"));
        return orderCustomApplicationMapper.toResult(order);
    }

    @Transactional
    @Override
    public List<OrderCustomResult> listCustomOrders(User actor) {
        authorization.require(actor, Permission.VIEW_ORDER_CUSTOM);
        List<OrderCustom> orders = OrderSecurityRules.canAccessAllOrders(actor)
                ? orderCustomRepository.findAll()
                : orderCustomRepository.findAllByClientId(actor.getId());
        return orderCustomApplicationMapper.toResultList(orders);
    }

    @Transactional
    @Override
    public OrderCustomResult updateCustomOrderStatus(User actor, UUID orderId, OrderCustomStatus newStatus) {
        authorization.require(actor, Permission.UPDATE_ORDER_CUSTOM_STATUS);
        OrderSecurityRules.requireCanUpdateCustomStatus(actor, newStatus);

        OrderCustom order = orderCustomRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("no such order"));
        order.changeStatus(newStatus);
        orderCustomRepository.save(order);

        if (order.getStatus().equals(OrderCustomStatus.PAID)) {
            outboxUseCase.create(order);
        }

        return orderCustomApplicationMapper.toResult(order);
    }

    @Transactional
    @Override
    public OrderCustomResult cancelCustomOrder(User actor, UUID orderId) {
        authorization.require(actor, Permission.CANCEL_ORDER_CUSTOM);
        OrderCustom order = orderCustomRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("no such order"));
        OrderSecurityRules.requireCanCancelOwnedOrder(actor, order.getClient().getId());
        order.changeStatus(OrderCustomStatus.CANCELLED);
        orderCustomRepository.save(order);
        return orderCustomApplicationMapper.toResult(order);
    }

}
