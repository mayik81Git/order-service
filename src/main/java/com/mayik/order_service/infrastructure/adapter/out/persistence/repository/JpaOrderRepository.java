package com.mayik.order_service.infrastructure.adapter.out.persistence.repository;

import com.mayik.order_service.infrastructure.adapter.out.persistence.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface JpaOrderRepository extends JpaRepository<OrderEntity, UUID> {}
