package com.mayik.order_service.application.usecase;

import com.mayik.order_service.domain.model.OrderStatus;
import com.mayik.order_service.domain.repository.OrderRepository;
import com.mayik.order_service.application.port.out.OutboxPort;
import com.mayik.order_service.application.port.out.ProductValidatorPort;
import com.mayik.order_service.application.port.out.TxRunner;
import com.mayik.order_service.domain.exception.InsufficientStockException;
import com.mayik.order_service.domain.model.Order;
import com.mayik.order_service.domain.model.OrderItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

  @Mock private OrderRepository orderRepository;
  @Mock private OutboxPort outboxPort;
  @Mock private ProductValidatorPort productValidatorPort;
  @Mock private TxRunner txRunner;

  private OrderService orderService;

  @BeforeEach
  void setUp() {
    // Ejecuta el supplier directamente para simular una TX sin Spring
    lenient()
        .when(txRunner.inTransaction(any()))
        .thenAnswer(invocation -> ((Supplier<?>) invocation.getArgument(0)).get());

    orderService = new OrderService(orderRepository, productValidatorPort, outboxPort, txRunner);
  }

  @Test
  void createOrder_validatesStockOutsideTx_andPersistsOrderWithOutboxInsideTx() {
    Long productId = 1L;
    Order order = sampleOrder(productId, 2);

    when(productValidatorPort.isStockAvailable(productId, 2)).thenReturn(true);

    when(orderRepository.save(order)).thenReturn(order);

    Order result = orderService.createOrder(order);

    assertEquals(order, result);

    InOrder inOrder = inOrder(productValidatorPort, txRunner, orderRepository, outboxPort);
    inOrder.verify(productValidatorPort).isStockAvailable(productId, 2);
    inOrder.verify(txRunner).inTransaction(any());
    inOrder.verify(orderRepository).save(order);
    inOrder.verify(outboxPort).enqueueOrderCreated(order);
  }

  @Test
  void createOrder_throwsInsufficientStock_withoutOpeningTxOrSaving() {
    Long productId = 1L;
    Order order = sampleOrder(productId, 10);

    when(productValidatorPort.isStockAvailable(productId, 10)).thenReturn(false);

    assertThrows(InsufficientStockException.class, () -> orderService.createOrder(order));

    verifyNoInteractions(txRunner, orderRepository, outboxPort);
    verify(orderRepository, never()).save(any());
  }

  private Order sampleOrder(Long productId, int quantity) {
    OrderItem item = new OrderItem(productId, quantity, BigDecimal.TEN);
    List<OrderItem> items = List.of(item);

    return Order.builder()
        .id(UUID.randomUUID())
        .customerId("cust-1")
        .items(items)
        .status(OrderStatus.PENDING)
        .totalAmount(Order.calculateTotal(items))
        .createdAt(LocalDateTime.now())
        .build();
  }
}
