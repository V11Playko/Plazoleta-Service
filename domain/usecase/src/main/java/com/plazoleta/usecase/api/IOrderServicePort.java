package com.plazoleta.usecase.api;

import com.plazoleta.model.dish.Dish;
import com.plazoleta.model.order.Order;

import java.util.List;

public interface IOrderServicePort {

    void createOrder(Order order);

}
