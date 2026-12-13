package com.plazoleta.api.mapper;

import com.plazoleta.api.dto.response.EfficiencyResponseDto;
import com.plazoleta.model.efficiency.RestaurantEfficiency;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IEfficiencyResponseMapper {

    EfficiencyResponseDto toResponse(RestaurantEfficiency restaurantEfficiency);
}
