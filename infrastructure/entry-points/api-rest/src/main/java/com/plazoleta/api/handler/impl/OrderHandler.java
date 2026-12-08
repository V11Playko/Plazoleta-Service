package com.plazoleta.api.handler.impl;

import com.plazoleta.api.dto.request.OrderRequestDto;
import com.plazoleta.api.handler.IOrderHandler;
import com.plazoleta.api.mapper.IDishRequestMapper;
import com.plazoleta.api.mapper.IOrderRequestMapper;
import com.plazoleta.model.order.Order;
import com.plazoleta.usecase.api.IOrderServicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderHandler implements IOrderHandler {

    private final IOrderServicePort orderService;
    private final IOrderRequestMapper orderRequestMapper;
    private final IDishRequestMapper dishRequestMapper;


    @Override
    public void createOrder(OrderRequestDto orderRequestDto, Long idClient) {
        Order order = orderRequestMapper.toModel(orderRequestDto);
        order.setIdClient(idClient);
        orderService.createOrder(order);
    }
}
