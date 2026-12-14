package com.plazoleta.model.order.gateway;

import com.plazoleta.model.dish.Dish;
import com.plazoleta.model.order.Order;
import com.plazoleta.model.order.OrderStateType;

import java.util.List;

public interface IOrderPersistencePort {

    void createOrder(Order order);
    boolean hasActiveOrder(Long idClient);
    List<Order> listOrdersByRestaurantAndState(Long idRestaurant, OrderStateType orderState, int page, int pageSize);
    Order findOrderById(Long idOrder);
    void updateOrder(Order order);
    List<Long> findDeliveredOrderIdsByRestaurant(Long idRestaurant);
}
