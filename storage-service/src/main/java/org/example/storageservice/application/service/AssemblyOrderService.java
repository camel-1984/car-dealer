package org.example.storageservice.application.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.storageservice.application.authorization.Authorization;
import org.example.storageservice.application.authorization.Permission;
import org.example.storageservice.application.dto.Command.CreateAssemblyOrderCommand;
import org.example.storageservice.application.dto.Command.PutAssemblyOrderCommand;
import org.example.storageservice.application.dto.Result.AssemblyOrderResult;
import org.example.storageservice.application.mapper.AssemblyOrderApplicationMapper;
import org.example.storageservice.application.port.in.AssemblyOrderUseCase;
import org.example.storageservice.application.port.out.AssemblyOrderRepository;
import org.example.storageservice.application.port.out.CarModelRepository;
import org.example.storageservice.application.port.out.CarPartRepository;
import org.example.storageservice.application.port.out.CarRepository;
import org.example.storageservice.domain.exception.EntityNotFoundException;
import org.example.storageservice.domain.model.entity.AssemblyOrder;
import org.example.storageservice.domain.model.entity.User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AssemblyOrderService implements AssemblyOrderUseCase {

    private final AssemblyOrderRepository assemblyOrderRepository;
    private final CarRepository carRepository;
    private final CarModelRepository carModelRepository;
    private final CarPartRepository carPartRepository;
    private final AssemblyOrderApplicationMapper assemblyOrderApplicationMapper;
    private final Authorization authorization;

    @Override
    @Transactional
    public AssemblyOrderResult createAssemblyOrder(User actor, CreateAssemblyOrderCommand command) {
        authorization.require(actor, Permission.CREATE_ASSEMBLY_ORDER);
        requireExistingReferences(command.carId(), command.modelId(), command.requiredPartIds());

        AssemblyOrder assemblyOrder = AssemblyOrder.create(
                command.sourceOrderId(),
                command.sourceOrderType(),
                command.carId(),
                command.modelId(),
                command.requiredPartIds(),
                command.assigneeId()
        );

        return assemblyOrderApplicationMapper.toResult(assemblyOrderRepository.save(assemblyOrder));
    }

    @Override
    public AssemblyOrderResult getAssemblyOrder(User actor, UUID id) {
        authorization.require(actor, Permission.VIEW_ASSEMBLY_ORDER);
        AssemblyOrder assemblyOrder = assemblyOrderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Assembly order with id " + id + " not found"));
        return assemblyOrderApplicationMapper.toResult(assemblyOrder);
    }

    @Override
    public List<AssemblyOrderResult> listAssemblyOrders(User actor) {
        authorization.require(actor, Permission.VIEW_ASSEMBLY_ORDER_LIST);
        return assemblyOrderApplicationMapper.toResultList(assemblyOrderRepository.findAll());
    }

    @Override
    @Transactional
    public AssemblyOrderResult putAssemblyOrder(User actor, UUID id, PutAssemblyOrderCommand command) {
        authorization.require(actor, Permission.UPDATE_ASSEMBLY_ORDER);
        requireExistingReferences(command.carId(), command.modelId(), command.requiredPartIds());

        AssemblyOrder assemblyOrder = assemblyOrderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Assembly order with id " + id + " not found"));

        assemblyOrder.changeVehicleReference(command.carId(), command.modelId());
        assemblyOrder.changeRequiredPartIds(command.requiredPartIds());
        assemblyOrder.assignEmployee(command.assigneeId());
        assemblyOrder.changeStatus(command.status());

        return assemblyOrderApplicationMapper.toResult(assemblyOrderRepository.save(assemblyOrder));
    }

    @Override
    @Transactional
    public void deleteAssemblyOrder(User actor, UUID id) {
        authorization.require(actor, Permission.DELETE_ASSEMBLY_ORDER);
        assemblyOrderRepository.deleteById(id);
    }

    private void requireExistingReferences(UUID carId, UUID modelId, Set<UUID> requiredPartIds) {
        if (carId != null) {
            carRepository.findById(carId)
                    .orElseThrow(() -> new EntityNotFoundException("Car with id " + carId + " not found"));
        }
        if (modelId != null) {
            carModelRepository.findById(modelId)
                    .orElseThrow(() -> new EntityNotFoundException("Car model with id " + modelId + " not found"));
        }

        for (UUID partId : requiredPartIds) {
            carPartRepository.findById(partId)
                    .orElseThrow(() -> new EntityNotFoundException("Car part with id " + partId + " not found"));
        }
    }
}
