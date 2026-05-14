package org.example.storageservice.application.port.in;

import org.example.storageservice.application.dto.Command.CreateAssemblyOrderCommand;
import org.example.storageservice.application.dto.Command.PutAssemblyOrderCommand;
import org.example.storageservice.application.dto.Result.AssemblyOrderResult;
import org.example.storageservice.domain.model.entity.User;

import java.util.List;
import java.util.UUID;

public interface AssemblyOrderUseCase {

    AssemblyOrderResult createAssemblyOrder(User actor, CreateAssemblyOrderCommand command);

    AssemblyOrderResult getAssemblyOrder(User actor, UUID id);

    List<AssemblyOrderResult> listAssemblyOrders(User actor);

    AssemblyOrderResult putAssemblyOrder(User actor, UUID id, PutAssemblyOrderCommand command);

    void deleteAssemblyOrder(User actor, UUID id);
}
