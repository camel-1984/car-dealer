package org.example.orderservice.adapters.out.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import org.example.orderservice.domain.enums.OrderStockStatus;

import java.util.UUID;

@Entity
@Table(name = "order_stocks")
@Getter
public class OrderStockJpa extends BaseJpa {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private UserJpa client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "manager_id", nullable = false)
    private UserJpa manager;

    @Column(name = "car_id", nullable = false)
    private UUID carId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderStockStatus status;

    public OrderStockJpa(
            UUID id,
            UserJpa client,
            UserJpa manager,
            UUID carId,
            OrderStockStatus status
    ) {
        super(id);
        this.client = client;
        this.manager = manager;
        this.carId = carId;
        this.status = status;
    }

    protected OrderStockJpa() {}
}
