package com.mayik.order_service.infrastructure.adapter.out.persistence.mapper;


import com.mayik.order_service.domain.model.Order;
import com.mayik.order_service.infrastructure.adapter.out.persistence.entity.OrderEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderPersistenceMapper {
    OrderEntity toEntity(Order domain);
    Order toDomain(OrderEntity entity);
}