package com.plazoleta.model.dish.gateways;

import com.plazoleta.model.dish.Dish;

import java.util.List;

public interface IDishPersistencePort {

    void createDish(Dish dish);
    Dish getDishById(Long id);
    void updateDish(Dish dish);
    void updateDishState(Dish dish);
    List<Dish> getDishesCategorizedByRestaurant(Long restaurantId, Long idCategory, int page, int elementsXpage);
}
