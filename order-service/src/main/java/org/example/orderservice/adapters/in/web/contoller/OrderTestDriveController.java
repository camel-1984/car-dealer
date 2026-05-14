package org.example.orderservice.adapters.in.web.contoller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.orderservice.adapters.in.web.dto.Request.CreateOrderTestDriveRequest;
import org.example.orderservice.adapters.in.web.dto.Response.OrderTestDriveResponse;
import org.example.orderservice.adapters.in.web.mapper.OrderTestDriveWebMapper;
import org.example.orderservice.application.port.in.OrderTestDriveUseCase;
import org.example.orderservice.config.security.CurrentUserProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/orders/test-drive")
@RequiredArgsConstructor
public class OrderTestDriveController {

    private final OrderTestDriveUseCase orderTestDriveUseCase;
    private final OrderTestDriveWebMapper orderTestDriveWebMapper;
    private final CurrentUserProvider currentUserProvider;

    @PostMapping
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'CREATE_ORDER_TEST_DRIVE')")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderTestDriveResponse createOrder(@Valid @RequestBody CreateOrderTestDriveRequest request) {
        var actor = currentUserProvider.getCurrentUser();
        return orderTestDriveWebMapper.toResponse(orderTestDriveUseCase.createTestDriveOrder(actor, orderTestDriveWebMapper.toCommand(request)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'VIEW_ORDER_TEST_DRIVE') and " +
            "@orderAccessChecker.canReadTestDriveOrder(authentication, #id)")
    public OrderTestDriveResponse getOrder(@P("id") @PathVariable UUID id) {
        var actor = currentUserProvider.getCurrentUser();
        return orderTestDriveWebMapper.toResponse(orderTestDriveUseCase.getTestDriveOrderById(actor, id));
    }

    @GetMapping
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'VIEW_ORDER_TEST_DRIVE')")
    public List<OrderTestDriveResponse> listOrders() {
        var actor = currentUserProvider.getCurrentUser();
        return orderTestDriveWebMapper.toResponse(orderTestDriveUseCase.listTestDriveOrders(actor));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'REMOVE_TEST_DRIVE_ORDER') and " +
            "@orderAccessChecker.canCancelTestDriveOrder(authentication, #id)")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelOrder(@P("id") @PathVariable UUID id) {
        var actor = currentUserProvider.getCurrentUser();
        orderTestDriveUseCase.cancelTestDriveOrder(actor, id);
    }
}
