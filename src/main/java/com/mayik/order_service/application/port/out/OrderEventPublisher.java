package com.mayik.order_service.application.port.out;


import com.mayik.order_service.domain.model.Order;

public interface OrderEventPublisher {
    void publishOrderCreated(Order order);
}
