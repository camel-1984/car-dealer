package org.example.orderservice.adapters.in.web.contoller;

import jakarta.validation.Valid;
import org.example.orderservice.adapters.in.web.dto.Request.UpdateOrderCustomStatusRequest;
import lombok.RequiredArgsConstructor;
import org.example.orderservice.adapters.in.web.dto.Request.CreateOrderCustomRequest;
import org.example.orderservice.adapters.in.web.dto.Response.OrderCustomResponse;
import org.example.orderservice.adapters.in.web.mapper.OrderCustomWebMapper;
import org.example.orderservice.application.port.in.OrderCustomUseCase;
import org.example.orderservice.config.security.CurrentUserProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/orders/custom")
@RequiredArgsConstructor
public class OrderCustomController {

    private final OrderCustomUseCase orderCustomUseCase;
    private final OrderCustomWebMapper orderCustomWebMapper;
    private final CurrentUserProvider currentUserProvider;

    @PostMapping
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'CREATE_ORDER_CUSTOM')")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderCustomResponse createOrder(@Valid @RequestBody CreateOrderCustomRequest request) {
        var actor = currentUserProvider.getCurrentUser();
        return orderCustomWebMapper.toResponse(orderCustomUseCase.createCustomOrder(actor, orderCustomWebMapper.toCommand(request)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'VIEW_ORDER_CUSTOM') and " +
            "@orderAccessChecker.canReadCustomOrder(authentication, #id)")
    public OrderCustomResponse getOrder(@P("id") @PathVariable UUID id) {
        var actor = currentUserProvider.getCurrentUser();
        return orderCustomWebMapper.toResponse(orderCustomUseCase.getCustomOrderById(actor, id));
    }

    @GetMapping
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'VIEW_ORDER_CUSTOM')")
    public List<OrderCustomResponse> listOrders() {
        var actor = currentUserProvider.getCurrentUser();
        return orderCustomWebMapper.toResponse(orderCustomUseCase.listCustomOrders(actor));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'UPDATE_ORDER_CUSTOM_STATUS')")
    public OrderCustomResponse updateOrderStatus(@P("id") @PathVariable UUID id,
                                                 @Valid @RequestBody UpdateOrderCustomStatusRequest request) {
        var actor = currentUserProvider.getCurrentUser();
        return orderCustomWebMapper.toResponse(orderCustomUseCase.updateCustomOrderStatus(actor, id, request.status()));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'CANCEL_ORDER_CUSTOM') and " +
            "@orderAccessChecker.canCancelCustomOrder(authentication, #id)")
    public OrderCustomResponse cancelOrder(@P("id") @PathVariable UUID id) {
        var actor = currentUserProvider.getCurrentUser();
        return orderCustomWebMapper.toResponse(orderCustomUseCase.cancelCustomOrder(actor, id));
    }

}
