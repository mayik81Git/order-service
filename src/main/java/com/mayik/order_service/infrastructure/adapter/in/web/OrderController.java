package com.mayik.order_service.infrastructure.adapter.in.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mayik.order_service.application.port.in.OrderServiceUseCase;
import com.mayik.order_service.application.port.out.IdempotencyPort;
import com.mayik.order_service.application.port.out.IdempotencyPort.IdempotencyRecord;
import com.mayik.order_service.domain.model.Order;
import com.mayik.order_service.infrastructure.adapter.in.web.dto.OrderRequest;
import com.mayik.order_service.infrastructure.adapter.in.web.mapper.OrderWebMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

  private final OrderServiceUseCase orderServiceUseCase;
  private final OrderWebMapper orderWebMapper;
  private final IdempotencyPort idempotencyPort;
  private final ObjectMapper objectMapper;

  @PostMapping
  public ResponseEntity<String> createOrder(
      @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
      @RequestBody OrderRequest request) {
    String requestJson = toJson(request);
    String requestHash = sha256(requestJson);

    if (idempotencyKey != null && !idempotencyKey.isBlank()) {
      ResponseEntity<String> existingResponse = handleExistingKey(idempotencyKey, requestHash);
      if (existingResponse != null) {
        return existingResponse;
      }

      boolean acquired = idempotencyPort.tryAcquire(idempotencyKey, requestHash);
      if (!acquired) {
        ResponseEntity<String> racedResponse = handleExistingKey(idempotencyKey, requestHash);
        if (racedResponse != null) {
          return racedResponse;
        }
        throw new ResponseStatusException(
            HttpStatus.CONFLICT, "Idempotency key is already in progress");
      }
    }

    try {
      Order orderDomain = orderWebMapper.toDomain(request);
      Order createdOrder = orderServiceUseCase.createOrder(orderDomain);
      String responseJson = toJson(createdOrder);

      if (idempotencyKey != null && !idempotencyKey.isBlank()) {
        idempotencyPort.markCompleted(idempotencyKey, createdOrder.getId(), responseJson);
      }

      return ResponseEntity.status(HttpStatus.CREATED)
          .contentType(MediaType.APPLICATION_JSON)
          .body(responseJson);
    } catch (RuntimeException ex) {
      if (idempotencyKey != null && !idempotencyKey.isBlank()) {
        idempotencyPort.markFailed(idempotencyKey);
      }
      throw ex;
    }
  }

  @GetMapping("/{id}")
  public ResponseEntity<Order> getOrder(@PathVariable UUID id) {
    return ResponseEntity.ok(orderServiceUseCase.getOrder(id));
  }

  private ResponseEntity<String> handleExistingKey(String key, String requestHash) {
    Optional<IdempotencyRecord> existing = idempotencyPort.find(key);
    if (existing.isEmpty()) {
      return null;
    }

    IdempotencyRecord record = existing.get();
    if (!record.requestHash().equals(requestHash)) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "Idempotency-Key reused with a different request payload");
    }

    return switch (record.status()) {
      case "COMPLETED" ->
          ResponseEntity.status(HttpStatus.CREATED)
              .contentType(MediaType.APPLICATION_JSON)
              .body(record.responsePayload());
      case "IN_PROGRESS" ->
          throw new ResponseStatusException(
              HttpStatus.CONFLICT, "Request with this Idempotency-Key is already in progress");
      default -> null; // Si quedó en FAILED, permite reintentar adquisición
    };
  }

  private String toJson(Object value) {
    try {
      return objectMapper.writeValueAsString(value);
    } catch (JsonProcessingException ex) {
      throw new IllegalStateException("Failed to serialize order payload", ex);
    }
  }

  private String sha256(String value) {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(hash);
    } catch (NoSuchAlgorithmException ex) {
      throw new IllegalStateException("SHA-256 not available", ex);
    }
  }
}
