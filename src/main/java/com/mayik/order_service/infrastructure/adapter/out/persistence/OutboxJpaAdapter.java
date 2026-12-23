package com.mayik.order_service.infrastructure.adapter.out.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mayik.order_service.application.port.out.OutboxPort;
import com.mayik.order_service.domain.model.Order;
import com.mayik.order_service.infrastructure.adapter.out.persistence.entity.OutboxEventEntity;
import com.mayik.order_service.infrastructure.adapter.out.persistence.repository.OutboxEventJpaRepository;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class OutboxJpaAdapter implements OutboxPort {

    private final OutboxEventJpaRepository repository;
    private final ObjectMapper objectMapper;

    public OutboxJpaAdapter(OutboxEventJpaRepository repository, ObjectMapper objectMapper) {
        this.repository = Objects.requireNonNull(repository);
        this.objectMapper = Objects.requireNonNull(objectMapper);
    }

    @Override
    public void enqueueOrderCreated(Order order) {
        Objects.requireNonNull(order);
        Instant now = Instant.now();

        Map<String, Object> eventBody = Map.of(
                "orderId", order.getId(),
                "customerId", order.getCustomerId(),
                "status", order.getStatus().name(),
                "totalAmount", order.getTotalAmount(),
                "occurredAt", now
        );

        OutboxEventEntity entity = new OutboxEventEntity(
                UUID.randomUUID(),
                "ORDER",
                order.getId(),
                "ORDER_CREATED",
                toJson(eventBody),
                "PENDING",
                0,
                now,
                now,
                null
        );

        repository.save(entity);
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to serialize outbox event payload", ex);
        }
    }
}
