package com.plazoleta.usecase.dish;

import com.plazoleta.model.dish.Dish;
import com.plazoleta.model.dish.gateways.IDishPersistencePort;
import com.plazoleta.model.exception.UserIsNotOwnerException;
import com.plazoleta.model.restaurant.Restaurant;
import com.plazoleta.model.restaurant.gateways.IRestaurantPersistencePort;
import com.plazoleta.usecase.api.IDishServicePort;

public class DishUseCase implements IDishServicePort {

    private final IDishPersistencePort dishPersistencePort;
    private final IRestaurantPersistencePort restaurantPersistencePort;

    public DishUseCase(IDishPersistencePort dishPersistencePort, IRestaurantPersistencePort restaurantPersistencePort) {
        this.dishPersistencePort = dishPersistencePort;
        this.restaurantPersistencePort = restaurantPersistencePort;
    }

    @Override
    public void createDish(Dish dish) {
        Restaurant restaurant = restaurantPersistencePort
                .findRestaurantById(dish.getRestaurant().getId());

        if (!restaurant.getIdOwner().equals(dish.getRestaurant().getIdOwner())) {
            throw new UserIsNotOwnerException();
        }

        dish.setActive(true);
        dish.setRestaurant(restaurant);
        dishPersistencePort.createDish(dish);
    }
}
