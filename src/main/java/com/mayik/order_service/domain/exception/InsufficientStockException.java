package com.mayik.order_service.domain.exception;

public class InsufficientStockException extends DomainException {
  private final Long productId;

  public InsufficientStockException(Long productId) {
    super("Insufficient stock for productId=" + productId, "INSUFFICIENT_STOCK");
    this.productId = productId;
  }

  public Long getProductId() {
    return productId;
  }
}
