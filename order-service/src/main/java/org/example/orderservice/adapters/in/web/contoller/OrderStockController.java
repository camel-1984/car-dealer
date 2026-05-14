package org.example.orderservice.adapters.in.web.contoller;

import jakarta.validation.Valid;
import org.example.orderservice.adapters.in.web.dto.Request.UpdateOrderStockStatusRequest;
import lombok.RequiredArgsConstructor;
import org.example.orderservice.adapters.in.web.dto.Request.CreateOrderStockRequest;
import org.example.orderservice.adapters.in.web.dto.Response.OrderStockResponse;
import org.example.orderservice.adapters.in.web.mapper.OrderStockWebMapper;
import org.example.orderservice.application.port.in.OrderStockUseCase;
import org.example.orderservice.config.security.CurrentUserProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/orders/stock")
@RequiredArgsConstructor
public class OrderStockController {

    private final OrderStockUseCase orderStockUseCase;
    private final OrderStockWebMapper orderStockWebMapper;
    private final CurrentUserProvider currentUserProvider;

    @PostMapping
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'CREATE_ORDER_STOCK')")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderStockResponse createOrder(@Valid @RequestBody CreateOrderStockRequest request) {
        var actor = currentUserProvider.getCurrentUser();
        return orderStockWebMapper.toResponse(orderStockUseCase.createStockOrder(actor, orderStockWebMapper.toCommand(request)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'VIEW_ORDER_STOCK') and " +
            "@orderAccessChecker.canReadStockOrder(authentication, #id)")
    public OrderStockResponse getOrder(@P("id") @PathVariable UUID id) {
        var actor = currentUserProvider.getCurrentUser();
        return orderStockWebMapper.toResponse(orderStockUseCase.getStockOrderById(actor, id));
    }

    @GetMapping
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'VIEW_ORDER_STOCK')")
    public List<OrderStockResponse> listOrders() {
        var actor = currentUserProvider.getCurrentUser();
        return orderStockWebMapper.toResponse(orderStockUseCase.listStockOrders(actor));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'UPDATE_ORDER_STOCK_STATUS')")
    public OrderStockResponse updateOrderStatus(@P("id") @PathVariable UUID id,
                                                @Valid @RequestBody UpdateOrderStockStatusRequest request) {
        var actor = currentUserProvider.getCurrentUser();
        return orderStockWebMapper.toResponse(orderStockUseCase.updateStockOrderStatus(actor, id, request.status()));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'CANCEL_ORDER_STOCK') and " +
            "@orderAccessChecker.canCancelStockOrder(authentication, #id)")
    public OrderStockResponse cancelOrder(@P("id") @PathVariable UUID id) {
        var actor = currentUserProvider.getCurrentUser();
        return orderStockWebMapper.toResponse(orderStockUseCase.cancelStockOrder(actor, id));
    }
}
