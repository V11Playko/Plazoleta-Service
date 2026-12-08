package com.plazoleta.usecase.dish;

import com.plazoleta.model.dish.Dish;
import com.plazoleta.model.dish.gateways.IDishPersistencePort;
import com.plazoleta.model.exception.UserIsNotOwnerException;
import com.plazoleta.model.restaurant.Restaurant;
import com.plazoleta.model.restaurant.gateways.IRestaurantPersistencePort;
import com.plazoleta.usecase.api.IDishServicePort;

import java.util.List;

public class DishUseCase implements IDishServicePort {

    private final IDishPersistencePort dishPersistencePort;
    private final IRestaurantPersistencePort restaurantPersistencePort;

    public DishUseCase(IDishPersistencePort dishPersistencePort, IRestaurantPersistencePort restaurantPersistencePort) {
        this.dishPersistencePort = dishPersistencePort;
        this.restaurantPersistencePort = restaurantPersistencePort;
    }

    @Override
    public void createDish(Dish dish, Long idOwner) {
        Restaurant restaurant = restaurantPersistencePort
                .findRestaurantById(dish.getRestaurant().getId());

        if (!restaurant.getIdOwner().equals(idOwner)) {
            throw new UserIsNotOwnerException();
        }

        dish.setActive(true);
        dish.setRestaurant(restaurant);
        dishPersistencePort.createDish(dish);
    }

    @Override
    public Dish getDishById(Long id) {
        return dishPersistencePort.getDishById(id);
    }

    @Override
    public void updateDish(Dish dishUpdated, Long idOwner) {
        Dish dish = dishPersistencePort.getDishById(dishUpdated.getId());

        if (!dish.getRestaurant().getIdOwner().equals(idOwner)) {
            throw new UserIsNotOwnerException();
        }
        dish.setDescription(dishUpdated.getDescription());
        dish.setPrice(dishUpdated.getPrice());
        dishPersistencePort.updateDish(dish);
    }

    @Override
    public void updateDishState(Dish dishUpdated, Long idOwner) {
        Dish dish = dishPersistencePort.getDishById(dishUpdated.getId());

        if (!dish.getRestaurant().getIdOwner().equals(idOwner)) {
            throw new UserIsNotOwnerException();
        }

        dish.setActive(dishUpdated.isActive());
        dishPersistencePort.updateDishState(dish);
    }

    @Override
    public List<Dish> getDishesByRestaurant(Long restaurantId, Long idCategory, int page, int elementsXpage) {
        Restaurant restaurant = restaurantPersistencePort.findRestaurantById(restaurantId);
        List<Dish> dishes = dishPersistencePort.getDishesCategorizedByRestaurant(restaurant.getId(), idCategory, page, elementsXpage);

        return dishes;
    }
}
