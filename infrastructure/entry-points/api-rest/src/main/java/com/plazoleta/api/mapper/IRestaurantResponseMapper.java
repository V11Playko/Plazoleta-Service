package com.plazoleta.api.mapper;

import com.plazoleta.api.dto.response.RestaurantResponseDto;
import com.plazoleta.model.restaurant.Restaurant;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IRestaurantResponseMapper {

    RestaurantResponseDto  toRestaurantResponseDto(Restaurant restaurant);
}
