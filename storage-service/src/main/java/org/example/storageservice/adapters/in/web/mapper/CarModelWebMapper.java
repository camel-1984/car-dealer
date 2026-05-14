package org.example.storageservice.adapters.in.web.mapper;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.adapters.in.web.contoller.CarModelController;
import org.example.storageservice.adapters.in.web.dto.Request.CreateCarModelRequest;
import org.example.storageservice.adapters.in.web.dto.Request.CreateCarRequest;
import org.example.storageservice.adapters.in.web.dto.Response.CarModelResponse;
import org.example.storageservice.application.dto.Command.CreateCarModelCommand;
import org.example.storageservice.application.dto.Result.CarModelResult;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CarModelWebMapper {

    CarModelResponse toResponse(CarModelResult result);

    List<CarModelResponse> toResponse(List<CarModelResult> result);

    CreateCarModelCommand toCommand(CreateCarModelRequest request);

}
