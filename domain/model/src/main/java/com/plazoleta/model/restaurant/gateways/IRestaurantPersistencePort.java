package com.plazoleta.model.restaurant.gateways;

import com.plazoleta.model.restaurant.Restaurant;

import java.util.List;

public interface IRestaurantPersistencePort {
    void createRestaurant(Restaurant restaurant);
    Restaurant findRestaurantById(Long id);
    List<Restaurant> getAllRestaurants(int page, int numberOfElements);
}
