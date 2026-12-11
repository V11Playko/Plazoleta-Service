package com.plazoleta.api.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderDishResponseDto {

    private Long idDish;
    private String name;
    private int amount;
}
