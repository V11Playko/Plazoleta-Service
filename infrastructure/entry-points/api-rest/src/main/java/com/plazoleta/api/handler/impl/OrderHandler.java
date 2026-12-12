package com.plazoleta.api.handler.impl;

import com.plazoleta.api.dto.request.OrderRequestDto;
import com.plazoleta.api.dto.response.OrderResponseDto;
import com.plazoleta.api.handler.IOrderHandler;
import com.plazoleta.api.mapper.IOrderRequestMapper;
import com.plazoleta.api.mapper.IOrderResponseMapper;
import com.plazoleta.model.order.Order;
import com.plazoleta.model.order.OrderStateType;
import com.plazoleta.usecase.api.IOrderServicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderHandler implements IOrderHandler {

    private final IOrderServicePort orderService;
    private final IOrderRequestMapper orderRequestMapper;
    private final IOrderResponseMapper orderResponseMapper;


    @Override
    public void createOrder(OrderRequestDto orderRequestDto, Long idClient) {
        Order order = orderRequestMapper.toModel(orderRequestDto);
        order.setIdClient(idClient);
        orderService.createOrder(order);
    }

    @Override
    public List<OrderResponseDto> listOrdersByState(OrderStateType orderState, int page, int pageSize, Long idEmployee) {
        return orderService.listOrdersByState(orderState, page, pageSize, idEmployee).stream()
                .map(orderResponseMapper::toResponse)
                .toList();
    }

    @Override
    public OrderResponseDto assignOrder(Long idEmployee, Long idOrder) {
        return orderResponseMapper.toResponse(orderService.assignOrder(idEmployee, idOrder));
    }

    @Override
    public OrderResponseDto markOrderReady(Long idEmployee, Long idOrder) {
        return orderResponseMapper.toResponse(orderService.markOrderReady(idEmployee, idOrder));
    }

    @Override
    public OrderResponseDto deliverOrder(Long idEmployee, Long idOrder, String pin) {
        return orderResponseMapper.toResponse(orderService.deliverOrder(idEmployee, idOrder, pin));
    }

    @Override
    public OrderResponseDto cancelOrder(Long idClient, Long idOrder) {
        return orderResponseMapper.toResponse(orderService.cancelOrder(idClient, idOrder));
    }
}
