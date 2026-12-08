package com.plazoleta.api.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderDishRequestDto {

    @NotNull
    private Long idDish;

    @NotNull
    @Positive
    private Integer amount;
}
