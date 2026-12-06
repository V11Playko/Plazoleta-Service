package com.plazoleta.jpa.mapper;

import com.plazoleta.jpa.entity.RestaurantEntity;
import com.plazoleta.model.restaurant.Restaurant;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IRestaurantEntityMapper {

    RestaurantEntity toEntity(Restaurant restaurant);
    Restaurant toRestaurantModel(RestaurantEntity restaurantEntity);
}
