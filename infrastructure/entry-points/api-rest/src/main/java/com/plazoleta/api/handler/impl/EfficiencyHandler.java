package com.plazoleta.api.handler.impl;

import com.plazoleta.api.dto.response.EfficiencyResponseDto;
import com.plazoleta.api.handler.IEfficiencyHandler;
import com.plazoleta.api.mapper.IEfficiencyResponseMapper;
import com.plazoleta.usecase.api.IEfficiencyServicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EfficiencyHandler implements IEfficiencyHandler {

    private final IEfficiencyServicePort efficiencyService;
    private final IEfficiencyResponseMapper efficiencyResponseMapper;

    @Override
    public EfficiencyResponseDto getRestaurantEfficiency(Long idRestaurant, Long idOwner) {
        return efficiencyResponseMapper.toResponse(efficiencyService.getRestaurantEfficiency(idRestaurant, idOwner));
    }
}
