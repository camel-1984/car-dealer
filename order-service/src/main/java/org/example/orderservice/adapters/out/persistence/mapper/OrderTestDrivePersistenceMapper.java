package org.example.orderservice.adapters.out.persistence.mapper;

import org.example.orderservice.adapters.out.persistence.entity.OrderTestDriveJpa;
import org.example.orderservice.adapters.out.persistence.entity.UserJpa;
import org.example.orderservice.domain.model.entity.OrderTestDrive;

public final class OrderTestDrivePersistenceMapper {

    private OrderTestDrivePersistenceMapper() {
    }

    public static OrderTestDriveJpa toJpa(OrderTestDrive orderTestDrive, UserJpa clientJpa) {
        return new OrderTestDriveJpa(
                orderTestDrive.getId(),
                clientJpa,
                orderTestDrive.getCarId(),
                orderTestDrive.getTestDriveDateTime()
        );
    }

    public static OrderTestDrive toDomain(OrderTestDriveJpa orderTestDriveJpa) {
        return new OrderTestDrive(
                orderTestDriveJpa.getId(),
                UserPersistenceMapper.toDomain(orderTestDriveJpa.getClient()),
                orderTestDriveJpa.getCarId(),
                orderTestDriveJpa.getTestDriveDateTime()
        );
    }
}
