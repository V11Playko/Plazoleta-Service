package com.plazoleta.api.mapper;

import com.plazoleta.api.dto.request.OrderDishRequestDto;
import com.plazoleta.api.dto.request.OrderRequestDto;
import com.plazoleta.model.order.Order;
import com.plazoleta.model.order.OrderDish;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IOrderRequestMapper {

    @Mapping(target = "restaurant.id", source = "idRestaurant")
    Order toModel(OrderRequestDto dto);

    @Mapping(target = "dish.id", source = "idDish")
    OrderDish toOrderDish(OrderDishRequestDto dto);

}
