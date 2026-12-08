package com.plazoleta.jpa.mapper;

import com.plazoleta.jpa.entity.OrderEntity;
import com.plazoleta.model.order.Order;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        uses = { IRestaurantEntityMapper.class, IDishEntityMapper.class},
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IOrderEntityMapper {

    Order toModel(OrderEntity orderEntity);

    OrderEntity toEntity(Order order);
}
