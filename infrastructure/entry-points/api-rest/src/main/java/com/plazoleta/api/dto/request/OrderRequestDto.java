package com.plazoleta.api.dto.request;

import com.plazoleta.api.dto.response.DishResponseDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class OrderRequestDto {

    @NotNull
    private Long idRestaurant;

    @NotEmpty
    @Valid
    private List<OrderDishRequestDto> dishes;

}
