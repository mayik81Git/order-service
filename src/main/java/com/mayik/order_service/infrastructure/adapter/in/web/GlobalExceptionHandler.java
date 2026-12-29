package com.mayik.order_service.infrastructure.adapter.in.web;

import com.mayik.order_service.domain.exception.DomainException;
import com.mayik.order_service.infrastructure.adapter.in.web.dto.ErrorResponse;
import feign.FeignException;
import feign.RetryableException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
    Map<String, String> details = new LinkedHashMap<>();
    for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
      details.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
    }
    log.warn("Validación fallida en request: {}", details);
    ErrorResponse error =
        new ErrorResponse("VALIDATION_ERROR", "Solicitud inválida", LocalDateTime.now(), details);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
    log.warn("Violación de restricción: {}", ex.getMessage());
    ErrorResponse error =
        new ErrorResponse(
            "CONSTRAINT_VIOLATION", ex.getMessage(), LocalDateTime.now(), Collections.emptyMap());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
  }

  @ExceptionHandler(MissingRequestHeaderException.class)
  public ResponseEntity<ErrorResponse> handleMissingHeader(MissingRequestHeaderException ex) {
    log.warn("Cabecera obligatoria ausente: {}", ex.getHeaderName());
    ErrorResponse error =
        new ErrorResponse(
            "MISSING_HEADER",
            "Falta la cabecera obligatoria: " + ex.getHeaderName(),
            LocalDateTime.now(),
            Collections.emptyMap());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ErrorResponse> handleNotReadable(HttpMessageNotReadableException ex) {
    log.warn("Cuerpo de petición no legible: {}", ex.getMessage());
    ErrorResponse error =
        new ErrorResponse(
            "INVALID_PAYLOAD",
            "El cuerpo de la petición no tiene un formato JSON válido",
            LocalDateTime.now(),
            Collections.emptyMap());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
  }

  @ExceptionHandler(DomainException.class)
  public ResponseEntity<ErrorResponse> handleDomainException(DomainException ex) {
    HttpStatus status =
        switch (ex.getCode()) {
          case "INSUFFICIENT_STOCK", "IDEMPOTENCY_CONFLICT" -> HttpStatus.CONFLICT;
          case "ORDER_NOT_FOUND" -> HttpStatus.NOT_FOUND;
          default -> HttpStatus.BAD_REQUEST;
        };

    log.warn("Error de dominio [{} -> {}]: {}", ex.getCode(), status.value(), ex.getMessage());
    ErrorResponse error =
        new ErrorResponse(
            ex.getCode(), ex.getMessage(), LocalDateTime.now(), Collections.emptyMap());
    return ResponseEntity.status(status).body(error);
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex) {
    log.warn("Conflicto de integridad en BD: {}", ex.getMostSpecificCause().getMessage());
    ErrorResponse error =
        new ErrorResponse(
            "DATA_CONFLICT",
            "Conflicto con el estado actual del recurso",
            LocalDateTime.now(),
            Collections.emptyMap());
    return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
  }

  @ExceptionHandler(RetryableException.class)
  public ResponseEntity<ErrorResponse> handleFeignTimeout(RetryableException ex) {
    log.error("Timeout o fallo de red llamando a servicio externo", ex);
    ErrorResponse error =
        new ErrorResponse(
            "UPSTREAM_TIMEOUT",
            "El servicio de productos no respondió a tiempo",
            LocalDateTime.now(),
            Collections.emptyMap());
    return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT).body(error);
  }

  @ExceptionHandler(FeignException.class)
  public ResponseEntity<ErrorResponse> handleFeignException(FeignException ex) {
    log.error("Error de comunicación con servicio externo (status={})", ex.status(), ex);
    ErrorResponse error =
        new ErrorResponse(
            "UPSTREAM_ERROR",
            "Error al consultar el servicio de productos",
            LocalDateTime.now(),
            Collections.emptyMap());
    return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(error);
  }

  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<ErrorResponse> handleResponseStatus(ResponseStatusException ex) {
    int status = ex.getStatusCode().value();
    String message = ex.getReason() != null ? ex.getReason() : ex.getStatusCode().toString();

    if (status >= 500) {
      log.error("Error de respuesta HTTP {}: {}", status, message, ex);
    } else {
      log.warn("Respuesta HTTP {}: {}", status, message);
    }

    ErrorResponse error =
        new ErrorResponse(
            ex.getStatusCode().toString(), message, LocalDateTime.now(), Collections.emptyMap());
    return ResponseEntity.status(ex.getStatusCode()).body(error);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleGeneralException(Exception ex) {
    log.error("Error no controlado: ", ex);
    ErrorResponse error =
        new ErrorResponse(
            "INTERNAL_SERVER_ERROR",
            "Ha ocurrido un error inesperado en el servidor",
            LocalDateTime.now(),
            Collections.emptyMap());
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
  }
}
