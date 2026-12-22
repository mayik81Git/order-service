package com.mayik.order_service.domain.model;

import lombok.Builder;
import lombok.Getter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class Order {
    private final UUID id;
    private final String customerId;
    private final List<OrderItem> items;
    private OrderStatus status;
    private final BigDecimal totalAmount;
    private final LocalDateTime createdAt;

    /**
     * Lógica de negocio: Calcula el total basándose en los items
     */
    public static BigDecimal calculateTotal(List<OrderItem> items) {
        return items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void markAsPaid() {
        if (this.status != OrderStatus.PENDING) {
            throw new IllegalStateException("Solo se puede pagar un pedido en estado PENDIENTE");
        }
        this.status = OrderStatus.PAID;
    }
}
