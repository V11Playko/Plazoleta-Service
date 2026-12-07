package com.plazoleta.jpa.adapter;

import com.plazoleta.jpa.mapper.IDishEntityMapper;
import com.plazoleta.jpa.repository.IDishRepository;
import com.plazoleta.model.dish.Dish;
import com.plazoleta.model.dish.gateways.IDishPersistencePort;
import com.plazoleta.model.exception.DishNotFoundException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DishJpaAdapter implements IDishPersistencePort {

    private final IDishRepository dishRepository;
    private final IDishEntityMapper dishEntityMapper;

    @Override
    public void createDish(Dish dish) {
        dishRepository.save(dishEntityMapper.toEntity(dish));
    }

    @Override
    public Dish getDishById(Long id) {
        return dishEntityMapper.toModel(dishRepository.findById(id)
                .orElseThrow(DishNotFoundException::new));
    }


    @Override
    public void updateDish(Dish dish) {
        dishRepository.save(dishEntityMapper.toEntity(dish));
    }

    @Override
    public void updateDishState(Dish dish) {
        dishRepository.save(dishEntityMapper.toEntity(dish));
    }
}
