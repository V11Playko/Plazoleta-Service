package com.plazoleta.usecase.order;

import com.plazoleta.model.dish.Dish;
import com.plazoleta.model.dish.gateways.IDishPersistencePort;
import com.plazoleta.model.exception.ClientHasActiveOrderException;
import com.plazoleta.model.exception.DishNotAvailableException;
import com.plazoleta.model.order.Order;
import com.plazoleta.model.order.OrderStateType;
import com.plazoleta.model.order.gateway.IOrderPersistencePort;
import com.plazoleta.model.order.OrderDish;
import com.plazoleta.model.restaurant.Restaurant;
import com.plazoleta.model.restaurant.gateways.IRestaurantPersistencePort;
import com.plazoleta.usecase.api.IOrderServicePort;

import java.time.LocalDateTime;

public class OrderUseCase implements IOrderServicePort {

    private final IOrderPersistencePort orderPersistencePort;
    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final IDishPersistencePort dishPersistencePort;

    public OrderUseCase(IOrderPersistencePort orderPersistencePort, IRestaurantPersistencePort restaurantPersistencePort, IDishPersistencePort dishPersistencePort) {
        this.orderPersistencePort = orderPersistencePort;
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.dishPersistencePort = dishPersistencePort;
    }


    @Override
    public void createOrder(Order order) {
        if (orderPersistencePort.hasActiveOrder(order.getIdClient())) {
            throw new ClientHasActiveOrderException();
        }
        Restaurant restaurant = restaurantPersistencePort.findRestaurantById(order.getRestaurant().getId());

        for (OrderDish item : order.getDishes()) {
            Dish dish = dishPersistencePort.getDishById(item.getDish().getId());
            if (!dish.getRestaurant().getId().equals(restaurant.getId()) || !dish.isActive()) {
                throw new DishNotAvailableException();
            }
            item.setDish(dish);
        }

        order.setRestaurant(restaurant);
        order.setState(OrderStateType.PENDIENTE);
        order.setDate(LocalDateTime.now());
        orderPersistencePort.createOrder(order);
    }
}
