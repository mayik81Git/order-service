package com.mayik.order_service.infrastructure.adapter.in.web;

import com.mayik.order_service.domain.exception.DomainException;
import com.mayik.order_service.infrastructure.adapter.in.web.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Collections;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(DomainException.class)
  public ResponseEntity<ErrorResponse> handleDomainException(DomainException ex) {
    ErrorResponse error =
        new ErrorResponse(
            ex.getCode(), ex.getMessage(), LocalDateTime.now(), Collections.emptyMap());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleGeneralException(Exception ex) {
    log.error("Error no controlado: ", ex);
    ErrorResponse error =
        new ErrorResponse(
            "INTERNAL_SERVER_ERROR",
            "Ha ocurrido un error inesperado en el servidor",
            LocalDateTime.now(),
            null);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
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
}
