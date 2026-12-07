package com.plazoleta.api.handler;

import com.plazoleta.api.dto.request.DishRequestDto;

public interface IDishHandler {
    void createDish(DishRequestDto dishRequestDto);
}
