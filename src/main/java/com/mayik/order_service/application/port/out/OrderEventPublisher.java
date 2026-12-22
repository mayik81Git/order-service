package com.mayik.order_service.domain.repository;


import com.mayik.order_service.domain.model.Order;

public interface OrderEventPublisher {
    void publishOrderCreated(Order order);
}
