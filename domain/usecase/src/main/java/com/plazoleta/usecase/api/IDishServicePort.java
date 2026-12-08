package com.plazoleta.usecase.api;

import com.plazoleta.model.dish.Dish;

import java.util.List;

public interface IDishServicePort {
    void createDish(Dish dish, Long idOwner);
    Dish getDishById(Long id);
    void updateDish(Dish dish,  Long idOwner);
    void updateDishState(Dish dish, Long idOwner);
    List<Dish> getDishesByRestaurant(Long restaurantId, Long idCategory, int page, int elementsXpage);
}
