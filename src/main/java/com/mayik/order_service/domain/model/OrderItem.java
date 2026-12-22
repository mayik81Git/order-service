package com.mayik.order_service.domain.model;

import java.math.BigDecimal;

/**
 * Value Object inmutable que representa una línea del pedido.
 */
public record OrderItem(
        Long productId,
        Integer quantity,
        BigDecimal price
) {
    public OrderItem {
        if (quantity <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        if (price.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("El precio debe ser positivo");
    }

    public BigDecimal getSubtotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}
