package com.mayik.order_service.infrastructure.adapter.out.persistence.repository;

import com.mayik.order_service.infrastructure.adapter.out.persistence.entity.IdempotencyKeyEntity;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaIdempotencyRepository extends JpaRepository<IdempotencyKeyEntity, String> {

  @Modifying
  @Query(
      value =
          """
                            INSERT INTO idempotency_keys (
                                idempotency_key, request_hash, status, order_id, response_payload, created_at, updated_at
                            )
                            VALUES (
                                :key, :requestHash, 'IN_PROGRESS', NULL, NULL, :now, :now
                            )
                            ON CONFLICT (idempotency_key) DO NOTHING
                            """,
      nativeQuery = true)
  int insertIfAbsent(
      @Param("key") String key,
      @Param("requestHash") String requestHash,
      @Param("now") Instant now);

  @Modifying
  @Query(
      value =
          """
                            UPDATE idempotency_keys
                            SET request_hash = :requestHash,
                                status = 'IN_PROGRESS',
                                order_id = NULL,
                                response_payload = NULL,
                                updated_at = :now
                            WHERE idempotency_key = :key
                              AND status = 'FAILED'
                            """,
      nativeQuery = true)
  int reacquireIfFailed(
      @Param("key") String key,
      @Param("requestHash") String requestHash,
      @Param("now") Instant now);

  @Modifying
  @Query(
      value =
          """
                            UPDATE idempotency_keys
                            SET status = 'COMPLETED',
                                order_id = :orderId,
                                response_payload = CAST(:responsePayload AS jsonb),
                                updated_at = :now
                            WHERE idempotency_key = :key
                            """,
      nativeQuery = true)
  void markCompleted(
      @Param("key") String key,
      @Param("orderId") UUID orderId,
      @Param("responsePayload") String responsePayload,
      @Param("now") Instant now);
}
