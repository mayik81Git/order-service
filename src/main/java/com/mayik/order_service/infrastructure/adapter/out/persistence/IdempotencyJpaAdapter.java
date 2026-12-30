package com.mayik.order_service.infrastructure.adapter.out.persistence;

import com.mayik.order_service.application.port.out.IdempotencyPort;
import com.mayik.order_service.infrastructure.adapter.out.persistence.repository.JpaIdempotencyRepository;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class IdempotencyJpaAdapter implements IdempotencyPort {

  private final JpaIdempotencyRepository repository;

  public IdempotencyJpaAdapter(JpaIdempotencyRepository repository) {
    this.repository = Objects.requireNonNull(repository);
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<IdempotencyRecord> find(String key) {
    return repository
        .findById(key)
        .map(
            entity ->
                new IdempotencyRecord(
                    entity.getIdempotencyKey(),
                    entity.getRequestHash(),
                    entity.getStatus(),
                    entity.getOrderId(),
                    entity.getResponsePayload()));
  }

  @Override
  @Transactional
  public boolean tryAcquire(String key, String requestHash) {
    Instant now = Instant.now();
    if (repository.insertIfAbsent(key, requestHash, now) == 1) {
      return true;
    }
    return repository.reacquireIfFailed(key, requestHash, now) == 1;
  }

  @Override
  @Transactional
  public void markCompleted(String key, UUID orderId, String responsePayload) {
    repository.markCompleted(key, orderId, responsePayload, Instant.now());
  }

  @Override
  @Transactional
  public void markFailed(String key) {
    repository
        .findById(key)
        .ifPresent(
            entity -> {
              entity.markFailed(Instant.now());
              repository.save(entity);
            });
  }
}
