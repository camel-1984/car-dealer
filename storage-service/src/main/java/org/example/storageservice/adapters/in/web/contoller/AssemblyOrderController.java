package org.example.storageservice.adapters.in.web.contoller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.storageservice.adapters.in.web.dto.Request.CreateAssemblyOrderRequest;
import org.example.storageservice.adapters.in.web.dto.Request.PutAssemblyOrderRequest;
import org.example.storageservice.adapters.in.web.dto.Response.AssemblyOrderResponse;
import org.example.storageservice.adapters.in.web.mapper.AssemblyOrderWebMapper;
import org.example.storageservice.application.port.in.AssemblyOrderUseCase;
import org.example.storageservice.config.security.CurrentUserProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/assembly-orders")
@RequiredArgsConstructor
public class AssemblyOrderController {

    private final AssemblyOrderUseCase assemblyOrderUseCase;
    private final AssemblyOrderWebMapper assemblyOrderWebMapper;
    private final CurrentUserProvider currentUserProvider;

    @PostMapping
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'CREATE_ASSEMBLY_ORDER')")
    @ResponseStatus(HttpStatus.CREATED)
    public AssemblyOrderResponse createAssemblyOrder(@Valid @RequestBody CreateAssemblyOrderRequest request) {
        var actor = currentUserProvider.getCurrentUser();
        return assemblyOrderWebMapper.toResponse(
                assemblyOrderUseCase.createAssemblyOrder(actor, assemblyOrderWebMapper.toCommand(request))
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'VIEW_ASSEMBLY_ORDER')")
    public AssemblyOrderResponse getAssemblyOrder(@P("id") @PathVariable UUID id) {
        var actor = currentUserProvider.getCurrentUser();
        return assemblyOrderWebMapper.toResponse(assemblyOrderUseCase.getAssemblyOrder(actor, id));
    }

    @GetMapping
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'VIEW_ASSEMBLY_ORDER_LIST')")
    public List<AssemblyOrderResponse> listAssemblyOrders() {
        var actor = currentUserProvider.getCurrentUser();
        return assemblyOrderWebMapper.toResponse(assemblyOrderUseCase.listAssemblyOrders(actor));
    }

    @PutMapping("/{id}")
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'UPDATE_ASSEMBLY_ORDER')")
    public AssemblyOrderResponse putAssemblyOrder(
            @P("id") @PathVariable UUID id,
            @Valid @RequestBody PutAssemblyOrderRequest request
    ) {
        var actor = currentUserProvider.getCurrentUser();
        return assemblyOrderWebMapper.toResponse(
                assemblyOrderUseCase.putAssemblyOrder(actor, id, assemblyOrderWebMapper.toCommand(request))
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'DELETE_ASSEMBLY_ORDER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAssemblyOrder(@P("id") @PathVariable UUID id) {
        var actor = currentUserProvider.getCurrentUser();
        assemblyOrderUseCase.deleteAssemblyOrder(actor, id);
    }
}
