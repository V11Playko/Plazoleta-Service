package com.plazoleta.usecase.restaurant;

import com.plazoleta.model.exception.OwnerNotFoundException;
import com.plazoleta.model.exception.UserIsNotOwnerException;
import com.plazoleta.model.restaurant.Restaurant;
import com.plazoleta.model.restaurant.gateways.IRestaurantPersistencePort;
import com.plazoleta.model.user.User;
import com.plazoleta.model.user.gateways.IUserClientPort;
import com.plazoleta.usecase.api.IRestaurantServicePort;

import java.util.List;

public class RestaurantUseCase implements IRestaurantServicePort {

    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final IUserClientPort userClientPort;


    public RestaurantUseCase(IRestaurantPersistencePort restaurantPersistencePort, IUserClientPort userClientPort) {
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.userClientPort = userClientPort;
    }


    @Override
    public void createRestaurant(Restaurant restaurant) {
        User owner = userClientPort.findUserById(restaurant.getIdOwner())
                .orElseThrow(OwnerNotFoundException::new);

        if (!"ROLE_OWNER".equals(owner.getRoleName())) {
            throw new UserIsNotOwnerException();
        }
        restaurantPersistencePort.createRestaurant(restaurant);
    }

    @Override
    public List<Restaurant> getAllRestaurants(int page, int numberOfElements) {
        return restaurantPersistencePort.getAllRestaurants(page, numberOfElements);
    }
}
