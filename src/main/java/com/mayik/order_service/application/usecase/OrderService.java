package com.mayik.order_service.application.usecase;

import com.mayik.order_service.application.port.in.OrderServiceUseCase;
import com.mayik.order_service.domain.exception.DomainException;
import com.mayik.order_service.domain.model.Order;
import com.mayik.order_service.application.port.out.OrderEventPublisher;
import com.mayik.order_service.domain.repository.OrderRepository;
import com.mayik.order_service.application.port.out.ProductValidatorPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService implements OrderServiceUseCase {

    private final OrderRepository orderRepository;
    private final OrderEventPublisher orderEventPublisher;
    private final ProductValidatorPort productValidatorPort;

    @Override
    @Transactional
    public Order createOrder(Order order) {
        // VALIDACIÓN SÍNCRONA
        order.getItems().forEach(item -> {
            if (!productValidatorPort.isStockAvailable(item.productId(), item.quantity())) {
                throw new DomainException(
                        "Stock insuficiente para el producto: " + item.productId(),
                        "INSUFFICIENT_STOCK"
                );
            }
        });

        // PERSISTENCIA
        Order savedOrder = orderRepository.save(order);

        // COMUNICACIÓN ASÍNCRONA
        orderEventPublisher.publishOrderCreated(savedOrder);

        return savedOrder;
    }

    @Override
    @Transactional(readOnly = true)
    public Order getOrder(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found: " + id));
    }
}
