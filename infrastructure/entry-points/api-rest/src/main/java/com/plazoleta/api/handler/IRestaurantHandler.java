package com.plazoleta.api.handler;

import com.plazoleta.api.dto.request.RestaurantRequestDto;
import com.plazoleta.api.dto.response.RestaurantForClientResponseDto;

import java.util.List;

public interface IRestaurantHandler {
    void createRestaurant(RestaurantRequestDto restaurantRequestDto);
    List<RestaurantForClientResponseDto> getAllRestaurants(int page, int numberOfElements);
    void assignEmployee(Long idRestaurant, Long idEmployee, Long idOwner);
}
