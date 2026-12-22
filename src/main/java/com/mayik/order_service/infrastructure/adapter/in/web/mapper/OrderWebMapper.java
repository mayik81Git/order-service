package com.mayik.order_service.infrastructure.adapter.in.web.mapper;

import com.mayik.order_service.domain.model.Order;
import com.mayik.order_service.domain.model.OrderItem;
import com.mayik.order_service.domain.model.OrderStatus;
import com.mayik.order_service.infrastructure.adapter.in.web.dto.OrderRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, imports = {UUID.class, LocalDateTime.class, OrderStatus.class})
public interface OrderWebMapper {

    @Mapping(target = "id", expression = "java(UUID.randomUUID())")
    @Mapping(target = "createdAt", expression = "java(LocalDateTime.now())")
    @Mapping(target = "status", expression = "java(OrderStatus.PENDING)")
    @Mapping(target = "totalAmount", expression = "java(Order.calculateTotal(toDomainItems(request.items())))")
    Order toDomain(OrderRequest request);

    default List<OrderItem> toDomainItems(List<OrderRequest.OrderItemRequest> items) {
        return items.stream()
                .map(i -> new OrderItem (i.productId(), i.quantity(), i.price()))
                .toList();
    }
}
