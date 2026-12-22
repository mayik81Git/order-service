package com.mayik.order_service.application.port.out;

public interface ProductValidatorPort {
    boolean isStockAvailable(Long productId, Integer quantity);
}