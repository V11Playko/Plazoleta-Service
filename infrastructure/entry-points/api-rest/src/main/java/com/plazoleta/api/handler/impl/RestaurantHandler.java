package com.plazoleta.api.handler.impl;

import com.plazoleta.api.dto.request.RestaurantRequestDto;
import com.plazoleta.api.handler.IRestaurantHandler;
import com.plazoleta.api.mapper.IRestaurantRequestMapper;
import com.plazoleta.model.restaurant.Restaurant;
import com.plazoleta.usecase.api.IRestaurantServicePort;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class RestaurantHandler implements IRestaurantHandler {

    private final IRestaurantServicePort restaurantServicePort;
    private final IRestaurantRequestMapper restaurantRequestMapper;


    @Override
    public void createRestaurant(RestaurantRequestDto restaurantRequestDto) {
        Restaurant restaurant = restaurantRequestMapper.toRestaurant(restaurantRequestDto);
        restaurantServicePort.createRestaurant(restaurant);
    }
}
