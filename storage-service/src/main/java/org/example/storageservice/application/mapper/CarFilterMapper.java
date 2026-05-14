package org.example.storageservice.application.mapper;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.application.dto.Filter.CarFilter;
import org.example.storageservice.application.dto.Command.FilterCarCommand;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CarFilterMapper {

    CarFilter toFilter(FilterCarCommand command);
}
