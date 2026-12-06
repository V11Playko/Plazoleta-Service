package com.plazoleta.model.restaurant.gateways;

import com.plazoleta.model.restaurant.Restaurant;

public interface IRestaurantPersistencePort {
    void createRestaurant(Restaurant restaurant);
    Restaurant findRestaurantById(Long id);
}
