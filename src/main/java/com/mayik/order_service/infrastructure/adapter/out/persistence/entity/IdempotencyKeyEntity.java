package com.mayik.order_service.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "idempotency_keys")
public class IdempotencyKeyEntity {

    @Id
    @Column(name = "idempotency_key", nullable = false, length = 128)
    private String idempotencyKey;

    @Column(name = "request_hash", nullable = false, length = 64)
    private String requestHash;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    @Column(name = "order_id")
    private UUID orderId;

    @Column(name = "response_payload", columnDefinition = "jsonb")
    private String responsePayload;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected IdempotencyKeyEntity() {
    }

    public IdempotencyKeyEntity(
            String idempotencyKey,
            String requestHash,
            String status,
            UUID orderId,
            String responsePayload,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.idempotencyKey = idempotencyKey;
        this.requestHash = requestHash;
        this.status = status;
        this.orderId = orderId;
        this.responsePayload = responsePayload;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public String getRequestHash() {
        return requestHash;
    }

    public String getStatus() {
        return status;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public String getResponsePayload() {
        return responsePayload;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void markCompleted(UUID orderId, String responsePayload, Instant updatedAt) {
        this.status = "COMPLETED";
        this.orderId = orderId;
        this.responsePayload = responsePayload;
        this.updatedAt = updatedAt;
    }

    public void markFailed(Instant updatedAt) {
        this.status = "FAILED";
        this.updatedAt = updatedAt;
    }
}
