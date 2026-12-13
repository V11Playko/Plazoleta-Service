package com.plazoleta.usecase.api;

import com.plazoleta.model.efficiency.RestaurantEfficiency;

public interface IEfficiencyServicePort {

    RestaurantEfficiency getRestaurantEfficiency(Long idRestaurant, Long idOwner);
}
