package com.plazoleta.usecase.order;

import com.plazoleta.model.dish.Dish;
import com.plazoleta.model.dish.gateways.IDishPersistencePort;
import com.plazoleta.model.exception.ClientHasActiveOrderException;
import com.plazoleta.model.exception.DishNotAvailableException;
import com.plazoleta.model.exception.EmployeeNotAssignedToRestaurantException;
import com.plazoleta.model.exception.OrderAlreadyAssignedException;
import com.plazoleta.model.exception.OrderNotFoundException;
import com.plazoleta.model.exception.OrderNotFromRestaurantException;
import com.plazoleta.model.order.Order;
import com.plazoleta.model.order.OrderStateType;
import com.plazoleta.model.order.gateway.IOrderPersistencePort;
import com.plazoleta.model.order.OrderDish;
import com.plazoleta.model.restaurant.Restaurant;
import com.plazoleta.model.restaurant.gateways.IRestaurantEmployeePersistencePort;
import com.plazoleta.model.restaurant.gateways.IRestaurantPersistencePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class OrderUseCaseTest {

    @Mock
    private IOrderPersistencePort orderPersistencePort;

    @Mock
    private IDishPersistencePort dishPersistencePort;

    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;

    @Mock
    private IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort;

    @InjectMocks
    private OrderUseCase orderUseCase;

    private Order orderOf(Long clientId, Long restaurantId, Long dishId) {
        Restaurant restaurant = new Restaurant();
        restaurant.setId(restaurantId);
        Dish dish = new Dish();
        dish.setId(dishId);
        OrderDish item = new OrderDish();
        item.setDish(dish);

        Order order = new Order();
        order.setIdClient(clientId);
        order.setRestaurant(restaurant);
        order.setDishes(List.of(item));
        return order;
    }

    private Dish storedDish(Long dishId, Long restaurantId, boolean active) {
        Restaurant restaurant = new Restaurant();
        restaurant.setId(restaurantId);
        Dish dish = new Dish();
        dish.setId(dishId);
        dish.setRestaurant(restaurant);
        dish.setActive(active);
        return dish;
    }

    @Test
    void createOrder_shouldThrow_whenClientHasActiveOrder() {
        Order order = orderOf(5L, 1L, 10L);
        when(orderPersistencePort.hasActiveOrder(5L)).thenReturn(true);

        assertThrows(ClientHasActiveOrderException.class, () -> orderUseCase.createOrder(order));

        verifyNoInteractions(restaurantPersistencePort, dishPersistencePort);
        verify(orderPersistencePort, never()).createOrder(any());
    }

    @Test
    void createOrder_shouldThrow_whenDishBelongsToAnotherRestaurant() {
        Order order = orderOf(5L, 1L, 10L);
        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);

        when(restaurantPersistencePort.findRestaurantById(1L)).thenReturn(restaurant);
        when(dishPersistencePort.getDishById(10L)).thenReturn(storedDish(10L, 2L, true));

        assertThrows(DishNotAvailableException.class, () -> orderUseCase.createOrder(order));
        verify(orderPersistencePort, never()).createOrder(any());
    }

    @Test
    void createOrder_shouldThrow_whenDishIsInactive() {
        Order order = orderOf(5L, 1L, 10L);
        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);

        when(restaurantPersistencePort.findRestaurantById(1L)).thenReturn(restaurant);
        when(dishPersistencePort.getDishById(10L)).thenReturn(storedDish(10L, 1L, false));

        assertThrows(DishNotAvailableException.class, () -> orderUseCase.createOrder(order));
        verify(orderPersistencePort, never()).createOrder(any());
    }

    @Test
    void createOrder_shouldCompleteAndSaveOrder_whenEverythingIsValid() {
        Order order = orderOf(5L, 1L, 10L);
        Restaurant storedRestaurant = new Restaurant();
        storedRestaurant.setId(1L);
        Dish stored = storedDish(10L, 1L, true);

        when(restaurantPersistencePort.findRestaurantById(1L)).thenReturn(storedRestaurant);
        when(dishPersistencePort.getDishById(10L)).thenReturn(stored);

        orderUseCase.createOrder(order);

        assertEquals(OrderStateType.PENDIENTE, order.getState());
        assertNotNull(order.getDate());
        assertSame(storedRestaurant, order.getRestaurant());
        assertSame(stored, order.getDishes().get(0).getDish());
        verify(orderPersistencePort).createOrder(order);
    }

    @Test
    void listOrdersByState_shouldListOrdersOfTheEmployeeRestaurant() {
        List<Order> orders = List.of(new Order());
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(7L)).thenReturn(1L);
        when(orderPersistencePort.listOrdersByRestaurantAndState(1L, OrderStateType.PENDIENTE, 0, 10))
                .thenReturn(orders);

        List<Order> result = orderUseCase.listOrdersByState(OrderStateType.PENDIENTE, 0, 10, 7L);

        assertSame(orders, result);
    }

    @Test
    void listOrdersByState_shouldThrow_whenEmployeeDoesNotBelongToAnyRestaurant() {
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(7L))
                .thenThrow(new EmployeeNotAssignedToRestaurantException());

        assertThrows(EmployeeNotAssignedToRestaurantException.class,
                () -> orderUseCase.listOrdersByState(OrderStateType.PENDIENTE, 0, 10, 7L));

        verifyNoInteractions(orderPersistencePort);
    }

    private Order storedOrder(Long restaurantId, OrderStateType state, Long idChef) {
        Restaurant restaurant = new Restaurant();
        restaurant.setId(restaurantId);
        Order order = new Order();
        order.setId(20L);
        order.setRestaurant(restaurant);
        order.setState(state);
        order.setIdChef(idChef);
        return order;
    }

    @Test
    void assignOrder_shouldAssignEmployeeAndSetOrderInPreparation() {
        Order order = storedOrder(1L, OrderStateType.PENDIENTE, null);
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(7L)).thenReturn(1L);
        when(orderPersistencePort.findOrderById(20L)).thenReturn(order);

        Order result = orderUseCase.assignOrder(7L, 20L);

        assertSame(order, result);
        assertEquals(7L, result.getIdChef());
        assertEquals(OrderStateType.EN_PREPARACION, result.getState());
        verify(orderPersistencePort).updateOrder(order);
    }

    @Test
    void assignOrder_shouldThrow_whenOrderBelongsToAnotherRestaurant() {
        Order order = storedOrder(2L, OrderStateType.PENDIENTE, null);
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(7L)).thenReturn(1L);
        when(orderPersistencePort.findOrderById(20L)).thenReturn(order);

        assertThrows(OrderNotFromRestaurantException.class, () -> orderUseCase.assignOrder(7L, 20L));

        assertNull(order.getIdChef());
        verify(orderPersistencePort, never()).updateOrder(any());
    }

    @Test
    void assignOrder_shouldThrow_whenOrderAlreadyHasAnEmployee() {
        Order order = storedOrder(1L, OrderStateType.PENDIENTE, 8L);
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(7L)).thenReturn(1L);
        when(orderPersistencePort.findOrderById(20L)).thenReturn(order);

        assertThrows(OrderAlreadyAssignedException.class, () -> orderUseCase.assignOrder(7L, 20L));

        assertEquals(8L, order.getIdChef());
        verify(orderPersistencePort, never()).updateOrder(any());
    }

    @Test
    void assignOrder_shouldThrow_whenOrderIsNotPending() {
        Order order = storedOrder(1L, OrderStateType.LISTO, null);
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(7L)).thenReturn(1L);
        when(orderPersistencePort.findOrderById(20L)).thenReturn(order);

        assertThrows(OrderAlreadyAssignedException.class, () -> orderUseCase.assignOrder(7L, 20L));

        verify(orderPersistencePort, never()).updateOrder(any());
    }

    @Test
    void assignOrder_shouldThrow_whenOrderDoesNotExist() {
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(7L)).thenReturn(1L);
        when(orderPersistencePort.findOrderById(20L)).thenThrow(new OrderNotFoundException());

        assertThrows(OrderNotFoundException.class, () -> orderUseCase.assignOrder(7L, 20L));

        verify(orderPersistencePort, never()).updateOrder(any());
    }

    @Test
    void assignOrder_shouldThrow_whenEmployeeDoesNotBelongToAnyRestaurant() {
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(7L))
                .thenThrow(new EmployeeNotAssignedToRestaurantException());

        assertThrows(EmployeeNotAssignedToRestaurantException.class, () -> orderUseCase.assignOrder(7L, 20L));

        verifyNoInteractions(orderPersistencePort);
    }
}
