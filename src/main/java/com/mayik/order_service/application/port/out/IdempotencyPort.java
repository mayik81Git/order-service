package com.mayik.order_service.application.port.out;

import java.util.Optional;
import java.util.UUID;

public interface IdempotencyPort {

    Optional<IdempotencyRecord> find(String key);

    /**
     * Intenta reservar la clave de forma atómica.
     * Devuelve false si ya existía (para que el llamador compruebe hash/estado).
     */
    boolean tryAcquire(String key, String requestHash);

    void markCompleted(String key, UUID orderId, String responsePayload);

    void markFailed(String key);

    record IdempotencyRecord(
            String key,
            String requestHash,
            String status,
            UUID orderId,
            String responsePayload
    ) {
    }
}
