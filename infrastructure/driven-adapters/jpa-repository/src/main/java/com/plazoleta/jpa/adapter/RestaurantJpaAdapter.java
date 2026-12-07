package com.plazoleta.jpa.adapter;

import com.plazoleta.jpa.entity.RestaurantEntity;
import com.plazoleta.jpa.mapper.IRestaurantEntityMapper;
import com.plazoleta.jpa.repository.IRestaurantRepository;
import com.plazoleta.model.exception.RestaurantNotFoundException;
import com.plazoleta.model.restaurant.Restaurant;
import com.plazoleta.model.restaurant.gateways.IRestaurantPersistencePort;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class RestaurantJpaAdapter implements IRestaurantPersistencePort {

    private final IRestaurantRepository restaurantRepository;
    private final IRestaurantEntityMapper restaurantEntityMapper;

    @Override
    public void createRestaurant(Restaurant restaurant) {
        restaurantRepository.save(restaurantEntityMapper.toEntity(restaurant));
    }

    @Override
    public Restaurant findRestaurantById(Long id) {
        return restaurantEntityMapper.toRestaurantModel(restaurantRepository.findById(id)
                .orElseThrow(RestaurantNotFoundException::new));
    }
}
