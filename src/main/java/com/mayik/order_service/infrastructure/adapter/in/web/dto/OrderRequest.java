package com.mayik.order_service.infrastructure.adapter.in.web.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrderRequest(
        String customerId,
        List<OrderItemRequest> items
) {
    public record OrderItemRequest(
            Long productId,
            Integer quantity,
            BigDecimal price
    ) {}
}
