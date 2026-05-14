package org.example.storageservice.adapters.in.web.mapper;

import org.example.storageservice.adapters.in.web.dto.Request.CreateAssemblyOrderRequest;
import org.example.storageservice.adapters.in.web.dto.Request.PutAssemblyOrderRequest;
import org.example.storageservice.adapters.in.web.dto.Response.AssemblyOrderResponse;
import org.example.storageservice.application.dto.Command.CreateAssemblyOrderCommand;
import org.example.storageservice.application.dto.Command.PutAssemblyOrderCommand;
import org.example.storageservice.application.dto.Result.AssemblyOrderResult;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AssemblyOrderWebMapper {

    CreateAssemblyOrderCommand toCommand(CreateAssemblyOrderRequest request);

    PutAssemblyOrderCommand toCommand(PutAssemblyOrderRequest request);

    AssemblyOrderResponse toResponse(AssemblyOrderResult result);

    List<AssemblyOrderResponse> toResponse(List<AssemblyOrderResult> results);
}
