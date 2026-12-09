package com.plazoleta.usecase.api;

import com.plazoleta.model.restaurant.Restaurant;

import java.util.List;

public interface IRestaurantServicePort {

    void createRestaurant(Restaurant restaurant);

    List<Restaurant> getAllRestaurants(int page, int numberOfElements);

    void assignEmployee(Long idRestaurant, Long idEmployee, Long idOwner);
}
