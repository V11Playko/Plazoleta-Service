package com.plazoleta.api.mapper;

import com.plazoleta.api.dto.response.OrderDishResponseDto;
import com.plazoleta.api.dto.response.OrderResponseDto;
import com.plazoleta.model.order.Order;
import com.plazoleta.model.order.OrderDish;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IOrderResponseMapper {

    @Mapping(target = "idRestaurant", source = "restaurant.id")
    OrderResponseDto toResponse(Order order);

    @Mapping(target = "idDish", source = "dish.id")
    @Mapping(target = "name", source = "dish.name")
    OrderDishResponseDto toOrderDishResponse(OrderDish orderDish);
}
