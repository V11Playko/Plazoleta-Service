package com.plazoleta.usecase.api;

import com.plazoleta.model.dish.Dish;

public interface IDishServicePort {
    void createDish(Dish dish);
    Dish getDishById(Long id);
    void updateDish(Dish dish,  Long idOwner);
}
