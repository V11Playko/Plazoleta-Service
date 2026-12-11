package com.plazoleta.usecase.order;

import com.plazoleta.model.dish.Dish;
import com.plazoleta.model.dish.gateways.IDishPersistencePort;
import com.plazoleta.model.exception.ClientHasActiveOrderException;
import com.plazoleta.model.exception.DishNotAvailableException;
import com.plazoleta.model.exception.OrderAlreadyAssignedException;
import com.plazoleta.model.exception.OrderNotFromRestaurantException;
import com.plazoleta.model.order.Order;
import com.plazoleta.model.order.OrderStateType;
import com.plazoleta.model.order.gateway.IOrderPersistencePort;
import com.plazoleta.model.order.OrderDish;
import com.plazoleta.model.restaurant.Restaurant;
import com.plazoleta.model.restaurant.gateways.IRestaurantEmployeePersistencePort;
import com.plazoleta.model.restaurant.gateways.IRestaurantPersistencePort;
import com.plazoleta.usecase.api.IOrderServicePort;

import java.time.LocalDateTime;
import java.util.List;

public class OrderUseCase implements IOrderServicePort {

    private final IOrderPersistencePort orderPersistencePort;
    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final IDishPersistencePort dishPersistencePort;
    private final IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort;

    public OrderUseCase(IOrderPersistencePort orderPersistencePort, IRestaurantPersistencePort restaurantPersistencePort, IDishPersistencePort dishPersistencePort, IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort) {
        this.orderPersistencePort = orderPersistencePort;
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.dishPersistencePort = dishPersistencePort;
        this.restaurantEmployeePersistencePort = restaurantEmployeePersistencePort;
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

    @Override
    public List<Order> listOrdersByState(OrderStateType orderState, int page, int pageSize, Long idEmployee) {
        Long idRestaurant = restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(idEmployee);
        return orderPersistencePort.listOrdersByRestaurantAndState(idRestaurant, orderState, page, pageSize);
    }

    @Override
    public Order assignOrder(Long idEmployee, Long idOrder) {
        Long idRestaurant = restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(idEmployee);
        Order order = orderPersistencePort.findOrderById(idOrder);

        if (!order.getRestaurant().getId().equals(idRestaurant)) {
            throw new OrderNotFromRestaurantException();
        }
        if (order.getIdChef() != null || order.getState() != OrderStateType.PENDIENTE) {
            throw new OrderAlreadyAssignedException();
        }

        order.setIdChef(idEmployee);
        order.setState(OrderStateType.EN_PREPARACION);
        orderPersistencePort.updateOrder(order);
        return order;
    }
}
