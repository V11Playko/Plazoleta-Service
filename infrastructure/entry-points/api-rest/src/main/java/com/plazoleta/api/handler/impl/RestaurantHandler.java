package com.plazoleta.api.handler.impl;

import com.plazoleta.api.dto.request.RestaurantRequestDto;
import com.plazoleta.api.dto.response.RestaurantForClientResponseDto;
import com.plazoleta.api.handler.IRestaurantHandler;
import com.plazoleta.api.mapper.IRestaurantRequestMapper;
import com.plazoleta.api.mapper.IRestaurantResponseMapper;
import com.plazoleta.model.restaurant.Restaurant;
import com.plazoleta.usecase.api.IRestaurantServicePort;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class RestaurantHandler implements IRestaurantHandler {

    private final IRestaurantServicePort restaurantServicePort;
    private final IRestaurantRequestMapper restaurantRequestMapper;
    private final IRestaurantResponseMapper restaurantResponseMapper;


    @Override
    public void createRestaurant(RestaurantRequestDto restaurantRequestDto) {
        Restaurant restaurant = restaurantRequestMapper.toRestaurant(restaurantRequestDto);
        restaurantServicePort.createRestaurant(restaurant);
    }

    @Override
    public List<RestaurantForClientResponseDto> getAllRestaurants(int page, int numberOfElements) {
        return restaurantServicePort.getAllRestaurants(page, numberOfElements).stream()
                .map(restaurantResponseMapper::toListRestaurantResponseDto)
                .toList();
    }

    @Override
    public void assignEmployee(Long idRestaurant, Long idEmployee, Long idOwner) {
        restaurantServicePort.assignEmployee(idRestaurant, idEmployee, idOwner);
    }
}
