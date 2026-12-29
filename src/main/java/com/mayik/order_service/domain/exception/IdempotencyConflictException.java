package com.mayik.order_service.domain.exception;

public class IdempotencyConflictException extends DomainException {
  public IdempotencyConflictException(String key) {
    super("Idempotency-Key reuse with different payload: " + key, "IDEMPOTENCY_CONFLICT");
  }
}
