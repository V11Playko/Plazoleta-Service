package com.plazoleta.jpa.adapter;

import com.plazoleta.jpa.entity.OrderEntity;
import com.plazoleta.jpa.mapper.IOrderEntityMapper;
import com.plazoleta.jpa.repository.IOrderRepository;
import com.plazoleta.model.dish.Dish;
import com.plazoleta.model.order.Order;
import com.plazoleta.model.order.OrderStateType;
import com.plazoleta.model.order.gateway.IOrderPersistencePort;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class OrderJpaAdapter implements IOrderPersistencePort {

    private final IOrderRepository orderRepository;
    private final IOrderEntityMapper orderEntityMapper;


    @Override
    public void createOrder(Order order) {
        orderRepository.save(orderEntityMapper.toEntity(order));
    }

    @Override
    public boolean hasActiveOrder(Long idClient) {
        return orderRepository.existsByIdClientAndStateIn(idClient,
                List.of(OrderStateType.PENDIENTE, OrderStateType.EN_PREPARACION, OrderStateType.LISTO));
    }
}
