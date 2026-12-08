package com.plazoleta.api.handler.impl;

import com.plazoleta.api.dto.request.DishModifyRequestDto;
import com.plazoleta.api.dto.request.DishRequestDto;
import com.plazoleta.api.dto.request.DishStateRequestDto;
import com.plazoleta.api.dto.response.DishResponseDto;
import com.plazoleta.api.handler.IDishHandler;
import com.plazoleta.api.mapper.IDishRequestMapper;
import com.plazoleta.api.mapper.IDishResponseMapper;
import com.plazoleta.model.dish.Dish;
import com.plazoleta.usecase.api.IDishServicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DishHandler implements IDishHandler {

    private final IDishServicePort dishServicePort;
    private final IDishRequestMapper dishRequestMapper;
    private final IDishResponseMapper dishResponseMapper;

    @Override
    public void createDish(DishRequestDto dishRequestDto, Long idOwner) {
        dishServicePort.createDish(dishRequestMapper.toDish(dishRequestDto), idOwner);
    }

    @Override
    public DishResponseDto getDishById(Long id) {
        Dish dish = dishServicePort.getDishById(id);
        return dishResponseMapper.toResponseDish(dish);
    }

    @Override
    public void updateDish(DishModifyRequestDto dishModifyRequestDto, Long idOwner) {
        dishServicePort.updateDish(dishRequestMapper.toDishUpdated(dishModifyRequestDto), idOwner);
    }

    @Override
    public void updateDishState(DishStateRequestDto dishRequestDto, Long idOwner) {
        dishServicePort.updateDishState(dishRequestMapper.toDishState(dishRequestDto), idOwner);
    }

    @Override
    public List<DishResponseDto> getDishesByRestaurant(Long idRestaurant, Long idCategory, int page, int elementsXPage) {
        return dishServicePort.getDishesByRestaurant(idRestaurant, idCategory, page, elementsXPage).stream()
                .map(dishResponseMapper::toResponseDish)
                .toList();
    }
}
