package org.example.storageservice.adapters.in.web.mapper;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.adapters.in.web.dto.Request.CreateCarPartRequest;
import org.example.storageservice.adapters.in.web.dto.Response.CarPartResponse;
import org.example.storageservice.application.dto.Command.CreateCarPartCommand;
import org.example.storageservice.application.dto.Result.CarPartResult;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CarPartWebMapper {

    CreateCarPartCommand toCommand(CreateCarPartRequest request);

    CarPartResponse toResponse(CarPartResult result);

    List<CarPartResponse> toResponse(List<CarPartResult> results);
}

