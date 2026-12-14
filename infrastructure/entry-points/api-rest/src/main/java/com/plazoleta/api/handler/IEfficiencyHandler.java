package com.plazoleta.api.handler;

import com.plazoleta.api.dto.response.EfficiencyResponseDto;

public interface IEfficiencyHandler {

    EfficiencyResponseDto getRestaurantEfficiency(Long idRestaurant, Long idOwner);
}
