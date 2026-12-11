package org.example.orderservice.adapters.out.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import org.example.orderservice.domain.enums.OrderCustomStatus;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "order_customs")
@Getter
public class OrderCustomJpa extends BaseJpa {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private UserJpa client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "manager_id", nullable = false)
    private UserJpa manager;

    @Column(name = "car_model_id", nullable = false)
    private UUID modelId;

    @ElementCollection
    @CollectionTable(
            name = "order_custom_selected_parts",
            joinColumns = @JoinColumn(name = "order_custom_id")
    )
    @MapKeyColumn(name = "part_type")
    @Column(name = "part_id", nullable = false)
    private Map<String, UUID> selectedPartIds = new HashMap<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderCustomStatus status;

    public OrderCustomJpa(
            UUID id,
            UserJpa client,
            UserJpa manager,
            UUID modelId,
            Map<String, UUID> selectedPartIds,
            OrderCustomStatus status
    ) {
        super(id);
        this.client = client;
        this.manager = manager;
        this.modelId = modelId;
        this.status = status;

        if (selectedPartIds != null) {
            this.selectedPartIds.putAll(selectedPartIds);
        }
    }

    protected OrderCustomJpa() {}
}
