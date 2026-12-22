package com.mayik.order_service.domain.repository;

public interface ProductValidatorPort {
    boolean isStockAvailable(Long productId, Integer quantity);
}