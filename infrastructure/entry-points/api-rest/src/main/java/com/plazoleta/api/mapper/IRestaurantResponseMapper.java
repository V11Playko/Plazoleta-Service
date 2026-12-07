package com.plazoleta.api.mapper;

import com.plazoleta.api.dto.response.RestaurantForClientResponseDto;
import com.plazoleta.api.dto.response.RestaurantResponseDto;
import com.plazoleta.model.restaurant.Restaurant;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IRestaurantResponseMapper {

    RestaurantForClientResponseDto  toListRestaurantResponseDto(Restaurant restaurant);
}
