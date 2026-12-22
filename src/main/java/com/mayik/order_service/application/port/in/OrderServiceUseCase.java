package com.mayik.order_service.application.port.in;

import com.mayik.order_service.domain.model.Order;

import java.util.UUID;

public interface OrderServiceUseCase {
    Order createOrder(Order order);
    Order getOrder(UUID id);
}