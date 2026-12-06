package com.plazoleta.api.mapper;

import com.plazoleta.api.dto.request.DishModifyRequestDto;
import com.plazoleta.api.dto.request.DishRequestDto;
import com.plazoleta.model.dish.Dish;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IDishRequestMapper {

    @Mapping(target = "restaurant.id", source = "idRestaurant")
    @Mapping(target = "restaurant.idOwner", source = "idOwner")
    Dish toDish(DishRequestDto dishRequestDto);

    Dish toDishUpdated(DishModifyRequestDto dishModifyRequestDto);
}
