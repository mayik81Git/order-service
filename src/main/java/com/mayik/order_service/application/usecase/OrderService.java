package com.mayik.order_service.application.usecase;

import com.mayik.order_service.application.port.in.OrderServiceUseCase;
import com.mayik.order_service.application.port.out.OutboxPort;
import com.mayik.order_service.application.port.out.ProductValidatorPort;
import com.mayik.order_service.application.port.out.TxRunner;
import com.mayik.order_service.domain.exception.InsufficientStockException;
import com.mayik.order_service.domain.model.Order;
import com.mayik.order_service.domain.repository.OrderRepository;

import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

public class OrderService implements OrderServiceUseCase {

  private final OrderRepository orderRepository;
  private final ProductValidatorPort productValidatorPort;
  private final OutboxPort outboxPort;
  private final TxRunner txRunner;

  public OrderService(
      OrderRepository orderRepository,
      ProductValidatorPort productValidatorPort,
      OutboxPort outboxPort,
      TxRunner txRunner) {
    this.orderRepository = Objects.requireNonNull(orderRepository);
    this.productValidatorPort = Objects.requireNonNull(productValidatorPort);
    this.outboxPort = Objects.requireNonNull(outboxPort);
    this.txRunner = Objects.requireNonNull(txRunner);
  }

  public Order createOrder(Order order) {
    Objects.requireNonNull(order);

    // Validación síncrona fuera de la transacción de BD para no retener conexiones HikariCP
    order
        .getItems()
        .forEach(
            item -> {
              boolean available =
                  productValidatorPort.isStockAvailable(item.productId(), item.quantity());
              if (!available) {
                throw new InsufficientStockException(item.productId());
              }
            });

    return txRunner.inTransaction(
        () -> {
          Order savedOrder = orderRepository.save(order);
          outboxPort.enqueueOrderCreated(savedOrder);
          return savedOrder;
        });
  }

  @Override
  public Order getOrder(UUID id) {
    Objects.requireNonNull(id, "id must not be null");
    return orderRepository
        .findById(id)
        .orElseThrow(() -> new NoSuchElementException("Order not found: " + id));
  }
}
