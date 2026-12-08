package com.plazoleta.api.mapper;

import com.plazoleta.api.dto.response.DishResponseDto;
import com.plazoleta.model.dish.Dish;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IDishResponseMapper {

    @Mapping(target = "idRestaurant", source = "restaurant.id")
    @Mapping(target = "category", source = "category.name")
    DishResponseDto toResponseDish(Dish dish);

}
