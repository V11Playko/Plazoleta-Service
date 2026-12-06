package com.plazoleta.config;

import com.plazoleta.jpa.adapter.DishJpaAdapter;
import com.plazoleta.jpa.adapter.RestaurantJpaAdapter;
import com.plazoleta.jpa.mapper.IDishEntityMapper;
import com.plazoleta.jpa.mapper.IRestaurantEntityMapper;
import com.plazoleta.jpa.repository.IDishRepository;
import com.plazoleta.jpa.repository.IRestaurantRepository;
import com.plazoleta.model.dish.gateways.IDishPersistencePort;
import com.plazoleta.model.restaurant.gateways.IRestaurantPersistencePort;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class BeanConfiguration {
    private final IRestaurantRepository restaurantRepository;
    private final IRestaurantEntityMapper restaurantEntityMapper;
    private final IDishRepository dishRepository;
    private final IDishEntityMapper dishEntityMapper;

    @Bean
    public IRestaurantPersistencePort restaurantPersistencePort() {
        return new RestaurantJpaAdapter(restaurantRepository, restaurantEntityMapper);
    }

    @Bean
    public IDishPersistencePort dishPersistencePort() {
        return new DishJpaAdapter(dishRepository, dishEntityMapper);
    }
}
