package com.mayik.order_service.infrastructure.adapter.in.web;

import com.mayik.order_service.application.port.in.OrderServiceUseCase;
import com.mayik.order_service.domain.model.Order;
import com.mayik.order_service.infrastructure.adapter.in.web.dto.OrderRequest;
import com.mayik.order_service.infrastructure.adapter.in.web.mapper.OrderWebMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderServiceUseCase orderServiceUseCase;
    private final OrderWebMapper orderWebMapper;

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody OrderRequest request) {
        Order orderDomain = orderWebMapper.toDomain(request);
        Order createdOrder = orderServiceUseCase.createOrder(orderDomain);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable UUID id) {
        return ResponseEntity.ok(orderServiceUseCase.getOrder(id));
    }
}