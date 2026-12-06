package com.plazoleta.api.handler;

import com.plazoleta.api.dto.request.RestaurantRequestDto;

public interface IRestaurantHandler {
    void createRestaurant(RestaurantRequestDto restaurantRequestDto);
}
