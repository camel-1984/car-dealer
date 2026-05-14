package org.example.orderservice.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.orderservice.application.event.OrderApprovedEvent;
import org.example.orderservice.application.event.OrderRejectedEvent;
import org.example.orderservice.application.event.SourceOrderType;
import org.example.orderservice.application.port.out.OrderCustomRepository;
import org.example.orderservice.application.port.out.OrderStockRepository;
import org.example.orderservice.domain.enums.OrderCustomStatus;
import org.example.orderservice.domain.enums.OrderStockStatus;
import org.example.orderservice.domain.exception.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderStorageApprovalResultService {

    private final OrderStockRepository orderStockRepository;
    private final OrderCustomRepository orderCustomRepository;

    @Transactional
    public void handleApproved(OrderApprovedEvent event) {
        if (event.orderType() == SourceOrderType.STOCK) {
            var order = orderStockRepository.findById(event.orderId())
                    .orElseThrow(() -> new EntityNotFoundException("Stock order not found: " + event.orderId()));
            if (order.getStatus() != OrderStockStatus.PAID) {
                log.info("Skip approved event for stock order {} because current status is {}", event.orderId(), order.getStatus());
                return;
            }
            order.changeStatus(OrderStockStatus.READY_FOR_PICKUP);
            orderStockRepository.save(order);
            return;
        }

        var order = orderCustomRepository.findById(event.orderId())
                .orElseThrow(() -> new EntityNotFoundException("Custom order not found: " + event.orderId()));
        if (order.getStatus() != OrderCustomStatus.PAID) {
            log.info("Skip approved event for custom order {} because current status is {}", event.orderId(), order.getStatus());
            return;
        }
        order.changeStatus(OrderCustomStatus.READY_FOR_PICKUP);
        orderCustomRepository.save(order);
    }

    @Transactional
    public void handleRejected(OrderRejectedEvent event) {
        if (event.orderType() == SourceOrderType.STOCK) {
            var order = orderStockRepository.findById(event.orderId())
                    .orElseThrow(() -> new EntityNotFoundException("Stock order not found: " + event.orderId()));
            if (order.getStatus() != OrderStockStatus.PAID) {
                log.info("Skip rejected event for stock order {} because current status is {}", event.orderId(), order.getStatus());
                return;
            }
            order.changeStatus(OrderStockStatus.CANCELLED);
            orderStockRepository.save(order);
            return;
        }

        var order = orderCustomRepository.findById(event.orderId())
                .orElseThrow(() -> new EntityNotFoundException("Custom order not found: " + event.orderId()));
        if (order.getStatus() != OrderCustomStatus.PAID) {
            log.info("Skip rejected event for custom order {} because current status is {}", event.orderId(), order.getStatus());
            return;
        }
        order.changeStatus(OrderCustomStatus.CANCELLED);
        orderCustomRepository.save(order);
    }
}
