package com.plazoleta.api.handler;

import com.plazoleta.api.dto.request.OrderRequestDto;

public interface IOrderHandler {

    void createOrder(OrderRequestDto orderRequestDto, Long idClient);
}
