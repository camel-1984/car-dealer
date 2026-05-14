package org.example.orderservice.application.service;

import jakarta.transaction.Transactional;
import org.example.orderservice.application.authorization.Authorization;
import org.example.orderservice.application.authorization.OrderSecurityRules;
import org.example.orderservice.application.authorization.Permission;
import org.example.orderservice.application.dto.Command.CreateOrderStockCommand;
import org.example.orderservice.application.dto.Result.OrderStockResult;
import org.example.orderservice.application.mapper.OrderStockApplicationMapper;
import org.example.orderservice.application.port.in.OutboxUseCase;
import org.example.orderservice.domain.enums.OrderCustomStatus;
import org.example.orderservice.domain.enums.OrderStockStatus;
import org.example.orderservice.domain.enums.UserRole;
import org.example.orderservice.domain.exception.AuthorizationFailedException;
import org.example.orderservice.application.port.in.OrderStockUseCase;
import org.example.orderservice.application.port.out.CarRepository;
import org.example.orderservice.application.port.out.OrderStockRepository;
import org.example.orderservice.application.port.out.UserRepository;
import org.example.orderservice.domain.exception.EntityNotFoundException;
import org.example.orderservice.domain.model.entity.OrderStock;
import org.example.orderservice.domain.model.entity.User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class OrderStockService extends OrderCarBase implements OrderStockUseCase {

    private final OrderStockRepository orderStockRepository;
    private final OrderStockApplicationMapper orderStockApplicationMapper;

    public OrderStockService(UserRepository userRepository,
                             CarRepository carRepository, Authorization authorization,
                             OrderStockRepository orderStockRepository,
                             OrderStockApplicationMapper orderStockApplicationMapper, OutboxUseCase outboxUseCase) {
        super(userRepository, carRepository, authorization, outboxUseCase);
        this.orderStockRepository = orderStockRepository;
        this.orderStockApplicationMapper = orderStockApplicationMapper;
    }

    @Transactional
    @Override
    public OrderStockResult createStockOrder(User actor, CreateOrderStockCommand command) {
        getUser(actor.getId());
        if (!actor.hasRole(UserRole.USER)) {
            throw new AuthorizationFailedException("Must be a user");
        }
        authorization.require(actor, Permission.CREATE_ORDER_STOCK);
        var manager = pickAnyManager();
        ensureCarExists(command.carId());

        var order = OrderStock.create(actor, manager, command.carId(), OrderStockStatus.CREATED);
        orderStockRepository.save(order);
        return orderStockApplicationMapper.toResult(order);
    }

    @Transactional
    @Override
    public OrderStockResult getStockOrderById(User actor, UUID orderId) {
        authorization.require(actor, Permission.VIEW_ORDER_STOCK);
        OrderStock order = OrderSecurityRules.canAccessAllOrders(actor)
                ? orderStockRepository.findById(orderId)
                        .orElseThrow(() -> new EntityNotFoundException("no such order"))
                : orderStockRepository.findByIdAndClientId(orderId, actor.getId())
                        .orElseThrow(() -> new EntityNotFoundException("no such order"));
        return orderStockApplicationMapper.toResult(order);
    }

    @Transactional
    @Override
    public List<OrderStockResult> listStockOrders(User actor) {
        authorization.require(actor, Permission.VIEW_ORDER_STOCK);
        List<OrderStock> orders = OrderSecurityRules.canAccessAllOrders(actor)
                ? orderStockRepository.findAll()
                : orderStockRepository.findAllByClientId(actor.getId());
        return orderStockApplicationMapper.toResultList(orders);
    }

    @Transactional
    @Override
    public OrderStockResult updateStockOrderStatus(User actor, UUID orderId, OrderStockStatus newStatus) {
        authorization.require(actor, Permission.UPDATE_ORDER_STOCK_STATUS);
        OrderSecurityRules.requireCanUpdateStockStatus(actor, newStatus);

        OrderStock order = orderStockRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("no such order"));
        order.changeStatus(newStatus);
        orderStockRepository.save(order);

        if (order.getStatus().equals(OrderStockStatus.PAID)) {
            outboxUseCase.create(order);
        }

        return orderStockApplicationMapper.toResult(order);
    }

    @Transactional
    @Override
    public OrderStockResult cancelStockOrder(User actor, UUID orderId) {
        authorization.require(actor, Permission.CANCEL_ORDER_STOCK);
        OrderStock order = orderStockRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("no such order"));
        OrderSecurityRules.requireCanCancelOwnedOrder(actor, order.getClient().getId());
        order.changeStatus(OrderStockStatus.CANCELLED);
        orderStockRepository.save(order);
        return orderStockApplicationMapper.toResult(order);
    }

}
