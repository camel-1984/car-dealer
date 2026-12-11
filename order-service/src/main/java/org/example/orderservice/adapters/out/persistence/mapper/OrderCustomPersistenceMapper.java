package org.example.orderservice.adapters.out.persistence.mapper;

import org.example.orderservice.adapters.out.persistence.entity.OrderCustomJpa;
import org.example.orderservice.adapters.out.persistence.entity.UserJpa;
import org.example.orderservice.domain.model.entity.OrderCustom;
import org.example.orderservice.domain.model.vo.CarConfiguration;

public final class OrderCustomPersistenceMapper {

    private OrderCustomPersistenceMapper() {
    }

    public static OrderCustomJpa toJpa(
            OrderCustom orderCustom,
            UserJpa clientJpa,
            UserJpa managerJpa
    ) {
        return new OrderCustomJpa(
                orderCustom.getId(),
                clientJpa,
                managerJpa,
                orderCustom.getConfiguration().modelId(),
                orderCustom.getConfiguration().selectedPartIds(),
                orderCustom.getStatus()
        );
    }

    public static OrderCustom toDomain(OrderCustomJpa orderCustomJpa) {
        return new OrderCustom(
                orderCustomJpa.getId(),
                UserPersistenceMapper.toDomain(orderCustomJpa.getClient()),
                UserPersistenceMapper.toDomain(orderCustomJpa.getManager()),
                new CarConfiguration(orderCustomJpa.getModelId(), orderCustomJpa.getSelectedPartIds()),
                orderCustomJpa.getStatus()
        );
    }
}
