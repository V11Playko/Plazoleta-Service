package com.plazoleta.api.dto.response;

import com.plazoleta.model.order.OrderStateType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class OrderResponseDto {

    private Long id;
    private LocalDateTime date;
    private Long idClient;
    private OrderStateType state;
    private Long idChef;
    private Long idRestaurant;
    private List<OrderDishResponseDto> dishes;
}
