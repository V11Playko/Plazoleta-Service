package com.plazoleta.model.order.gateway;

import com.plazoleta.model.dish.Dish;
import com.plazoleta.model.order.Order;

import java.util.List;

public interface IOrderPersistencePort {

    void createOrder(Order order);
    boolean hasActiveOrder(Long idClient);
}
