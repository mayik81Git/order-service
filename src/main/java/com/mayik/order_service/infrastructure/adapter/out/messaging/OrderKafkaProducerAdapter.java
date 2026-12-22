package com.mayik.order_service.infrastructure.adapter.out.messaging;

import com.mayik.order_service.domain.model.Order;
import com.mayik.order_service.application.port.out.OrderEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderKafkaProducerAdapter implements OrderEventPublisher {

    private final KafkaTemplate<String, Order> kafkaTemplate;
    private static final String TOPIC = "order-created-events";

    @Override
    public void publishOrderCreated(Order order) {
        log.info("Publicando evento de creación de pedido: {}", order.getId());
        kafkaTemplate.send(TOPIC, order.getId().toString(), order);
    }
}
