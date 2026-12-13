package com.plazoleta.api.handler;

import com.plazoleta.api.dto.request.OrderRequestDto;
import com.plazoleta.api.dto.response.OrderResponseDto;
import com.plazoleta.model.order.OrderStateType;

import java.util.List;

public interface IOrderHandler {

    void createOrder(OrderRequestDto orderRequestDto, Long idClient);

    List<OrderResponseDto> listOrdersByState(OrderStateType orderState, int page, int pageSize, Long idEmployee);

    OrderResponseDto assignOrder(Long idEmployee, Long idOrder);

    OrderResponseDto markOrderReady(Long idEmployee, Long idOrder);

    OrderResponseDto deliverOrder(Long idEmployee, Long idOrder, String pin);

    OrderResponseDto cancelOrder(Long idClient, Long idOrder);
}
