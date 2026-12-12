package com.plazoleta.usecase.api;

import com.plazoleta.model.dish.Dish;
import com.plazoleta.model.order.Order;
import com.plazoleta.model.order.OrderStateType;

import java.util.List;

public interface IOrderServicePort {

    void createOrder(Order order);
    List<Order> listOrdersByState(OrderStateType orderState, int page, int pageSize, Long idEmployee);
    Order assignOrder(Long idEmployee, Long idOrder);
    Order markOrderReady(Long idEmployee, Long idOrder);
    Order deliverOrder(Long idEmployee, Long idOrder, String pin);
    Order cancelOrder(Long idClient, Long idOrder);
}
