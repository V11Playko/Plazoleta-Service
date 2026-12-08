package com.plazoleta.jpa.adapter;

import com.plazoleta.jpa.entity.RestaurantEntity;
import com.plazoleta.jpa.mapper.IRestaurantEntityMapper;
import com.plazoleta.jpa.repository.IRestaurantRepository;
import com.plazoleta.model.exception.RestaurantNotFoundException;
import com.plazoleta.model.restaurant.Restaurant;
import com.plazoleta.model.restaurant.gateways.IRestaurantPersistencePort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;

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

    @Override
    public List<Restaurant> getAllRestaurants(int page, int numberOfElements) {
        PageRequest sortedByName = PageRequest.of(page, numberOfElements
        , Sort.by("name").ascending());

        Page<RestaurantEntity> restaurantEntities = restaurantRepository.findAll(sortedByName);

        return restaurantEntities.getContent().stream()
                .map(restaurantEntityMapper::toRestaurantModel)
                .toList();
    }
}
