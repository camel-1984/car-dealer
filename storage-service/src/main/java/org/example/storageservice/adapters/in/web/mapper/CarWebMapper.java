package org.example.storageservice.adapters.in.web.mapper;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.adapters.in.web.dto.Request.CreateCarRequest;
import org.example.storageservice.adapters.in.web.dto.Request.FilterCarRequest;
import org.example.storageservice.adapters.in.web.dto.Request.PatchCarRequest;
import org.example.storageservice.adapters.in.web.dto.Request.PutCarRequest;
import org.example.storageservice.adapters.in.web.dto.Response.CarResponse;
import org.example.storageservice.application.dto.Command.CreateCarCommand;
import org.example.storageservice.application.dto.Command.FilterCarCommand;
import org.example.storageservice.application.dto.Command.PatchCarCommand;
import org.example.storageservice.application.dto.Command.PutCarCommand;
import org.example.storageservice.application.dto.Result.CarResult;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CarWebMapper {

    CarResponse toResponse(CarResult result);

    List<CarResponse> toResponse(List<CarResult> result);

    CreateCarCommand toCommand(CreateCarRequest request);

    PutCarCommand toCommand(PutCarRequest request);

    PatchCarCommand toCommand(PatchCarRequest request);

    FilterCarCommand toCommand(FilterCarRequest request);

}
