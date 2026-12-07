package com.plazoleta.model.dish.gateways;

import com.plazoleta.model.dish.Dish;

public interface IDishPersistencePort {

    void createDish(Dish dish);
    Dish getDishById(Long id);
    void updateDish(Dish dish);
    void updateDishState(Dish dish);
}
