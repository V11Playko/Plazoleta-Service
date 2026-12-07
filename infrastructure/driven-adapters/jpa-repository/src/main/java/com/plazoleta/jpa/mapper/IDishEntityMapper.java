package com.plazoleta.jpa.mapper;

import com.plazoleta.jpa.entity.DishEntity;
import com.plazoleta.model.dish.Dish;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        uses = IRestaurantEntityMapper.class,
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IDishEntityMapper {

    DishEntity toEntity(Dish dish);
    Dish toModel(DishEntity dishEntity);
}
