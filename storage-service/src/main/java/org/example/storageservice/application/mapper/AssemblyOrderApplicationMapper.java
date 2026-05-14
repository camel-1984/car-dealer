package org.example.storageservice.application.mapper;

import org.example.storageservice.application.dto.Result.AssemblyOrderResult;
import org.example.storageservice.domain.model.entity.AssemblyOrder;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AssemblyOrderApplicationMapper {

    AssemblyOrderResult toResult(AssemblyOrder assemblyOrder);

    List<AssemblyOrderResult> toResultList(List<AssemblyOrder> assemblyOrders);
}
