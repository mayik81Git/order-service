package com.mayik.order_service.infrastructure.adapter.out.persistence;

import com.mayik.order_service.domain.model.Order;
import com.mayik.order_service.domain.repository.OrderRepository;
import com.mayik.order_service.infrastructure.adapter.out.persistence.mapper.OrderPersistenceMapper;
import com.mayik.order_service.infrastructure.adapter.out.persistence.repository.JpaOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OrderPersistenceAdapter implements OrderRepository {

    private final JpaOrderRepository jpaOrderRepository;
    private final OrderPersistenceMapper mapper;

    @Override
    public Order save(Order order) {
        var entity = mapper.toEntity(order);
        var saved = jpaOrderRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Order> findById(UUID id) {
        return jpaOrderRepository.findById(id).map(mapper::toDomain);
    }
}