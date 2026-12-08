package com.plazoleta.api.handler;

import com.plazoleta.api.dto.request.DishModifyRequestDto;
import com.plazoleta.api.dto.request.DishRequestDto;
import com.plazoleta.api.dto.request.DishStateRequestDto;
import com.plazoleta.api.dto.response.DishResponseDto;

import java.util.List;

public interface IDishHandler {
    void createDish(DishRequestDto dishRequestDto, Long idOwner);
    DishResponseDto getDishById(Long id);
    void updateDish(DishModifyRequestDto dishRequestDto, Long idOwner);
    void updateDishState(DishStateRequestDto dishRequestDto, Long idOwner);
    List<DishResponseDto> getDishesByRestaurant(Long idRestaurant, Long idCategory, int page, int elementsXPage);
}
