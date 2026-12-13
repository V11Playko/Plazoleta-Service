package com.plazoleta.usecase.order;

import com.plazoleta.model.dish.Dish;
import com.plazoleta.model.dish.gateways.IDishPersistencePort;
import com.plazoleta.model.exception.ClientHasActiveOrderException;
import com.plazoleta.model.exception.ClientNotFoundException;
import com.plazoleta.model.exception.DishNotAvailableException;
import com.plazoleta.model.exception.MessagingServiceUnavailableException;
import com.plazoleta.model.exception.OrderNotAssignedToEmployeeException;
import com.plazoleta.model.exception.InvalidPinException;
import com.plazoleta.model.exception.OrderNotInPreparationException;
import com.plazoleta.model.exception.OrderNotReadyException;
import com.plazoleta.model.exception.OrderNotFromClientException;
import com.plazoleta.model.exception.TraceabilityServiceUnavailableException;
import com.plazoleta.model.exception.OrderCannotBeCancelledException;
import com.plazoleta.model.exception.EmployeeNotAssignedToRestaurantException;
import com.plazoleta.model.exception.OrderAlreadyAssignedException;
import com.plazoleta.model.exception.OrderNotFoundException;
import com.plazoleta.model.exception.OrderNotFromRestaurantException;
import com.plazoleta.model.notification.gateways.ISmsNotificationPort;
import com.plazoleta.model.order.Order;
import com.plazoleta.model.order.OrderStateType;
import com.plazoleta.model.order.gateway.IOrderPersistencePort;
import com.plazoleta.model.order.OrderDish;
import com.plazoleta.model.restaurant.Restaurant;
import com.plazoleta.model.restaurant.gateways.IRestaurantEmployeePersistencePort;
import com.plazoleta.model.restaurant.gateways.IRestaurantPersistencePort;
import com.plazoleta.model.traceability.OrderTrace;
import com.plazoleta.model.traceability.gateways.ITraceabilityPort;
import com.plazoleta.model.user.User;
import com.plazoleta.model.user.gateways.IAuthenticatedUserPort;
import com.plazoleta.model.user.gateways.IUserClientPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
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

    @Mock
    private IUserClientPort userClientPort;

    @Mock
    private ISmsNotificationPort smsNotificationPort;

    @Mock
    private ITraceabilityPort traceabilityPort;

    @Mock
    private IAuthenticatedUserPort authenticatedUserPort;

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
        when(authenticatedUserPort.getEmail()).thenReturn("client@mail.com");

        orderUseCase.createOrder(order);

        OrderTrace trace = capturedTrace();
        assertNull(trace.getPreviousState());
        assertEquals("PENDIENTE", trace.getNewState());
        assertEquals(5L, trace.getIdClient());
        assertEquals("client@mail.com", trace.getClientEmail());
        assertNull(trace.getIdEmployee());
        assertNull(trace.getEmployeeEmail());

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
        order.setIdClient(5L);
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(7L)).thenReturn(1L);
        when(orderPersistencePort.findOrderById(20L)).thenReturn(order);
        when(userClientPort.findUserById(5L)).thenReturn(Optional.of(clientWithEmail()));
        when(authenticatedUserPort.getEmail()).thenReturn("employee@mail.com");

        Order result = orderUseCase.assignOrder(7L, 20L);

        OrderTrace trace = capturedTrace();
        assertEquals(20L, trace.getIdOrder());
        assertEquals("PENDIENTE", trace.getPreviousState());
        assertEquals("EN_PREPARACION", trace.getNewState());
        assertEquals("client@mail.com", trace.getClientEmail());
        assertEquals(7L, trace.getIdEmployee());
        assertEquals("employee@mail.com", trace.getEmployeeEmail());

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

    private Order orderInPreparation(Long idChef) {
        Order order = storedOrder(1L, OrderStateType.EN_PREPARACION, idChef);
        order.setIdClient(5L);
        return order;
    }

    private User clientWithPhone() {
        User client = new User();
        client.setId(5L);
        client.setPhone("3001234567");
        client.setEmail("client@mail.com");
        return client;
    }

    @Test
    void markOrderReady_shouldSetPinAndReadyStateAndNotifyTheClient() {
        Order order = orderInPreparation(7L);
        when(orderPersistencePort.findOrderById(20L)).thenReturn(order);
        when(userClientPort.findUserById(5L)).thenReturn(Optional.of(clientWithPhone()));
        when(authenticatedUserPort.getEmail()).thenReturn("employee@mail.com");

        Order result = orderUseCase.markOrderReady(7L, 20L);

        OrderTrace trace = capturedTrace();
        assertEquals("EN_PREPARACION", trace.getPreviousState());
        assertEquals("LISTO", trace.getNewState());
        assertEquals("client@mail.com", trace.getClientEmail());
        assertEquals(7L, trace.getIdEmployee());
        assertEquals("employee@mail.com", trace.getEmployeeEmail());

        assertSame(order, result);
        assertEquals(OrderStateType.LISTO, result.getState());
        assertTrue(result.getPin().matches("\\d{6}"));
        verify(orderPersistencePort).updateOrder(order);
        ArgumentCaptor<String> message = ArgumentCaptor.forClass(String.class);
        verify(smsNotificationPort).sendSms(org.mockito.ArgumentMatchers.eq("3001234567"), message.capture());
        assertTrue(message.getValue().contains(result.getPin()));
    }

    @Test
    void markOrderReady_shouldThrow_whenOrderIsAssignedToAnotherEmployee() {
        when(orderPersistencePort.findOrderById(20L)).thenReturn(orderInPreparation(8L));

        assertThrows(OrderNotAssignedToEmployeeException.class, () -> orderUseCase.markOrderReady(7L, 20L));

        verify(orderPersistencePort, never()).updateOrder(any());
        verifyNoInteractions(smsNotificationPort);
    }

    @Test
    void markOrderReady_shouldThrow_whenOrderHasNoEmployeeAssigned() {
        when(orderPersistencePort.findOrderById(20L)).thenReturn(orderInPreparation(null));

        assertThrows(OrderNotAssignedToEmployeeException.class, () -> orderUseCase.markOrderReady(7L, 20L));

        verifyNoInteractions(smsNotificationPort);
    }

    @Test
    void markOrderReady_shouldThrow_whenOrderIsNotInPreparation() {
        Order order = storedOrder(1L, OrderStateType.PENDIENTE, 7L);
        when(orderPersistencePort.findOrderById(20L)).thenReturn(order);

        assertThrows(OrderNotInPreparationException.class, () -> orderUseCase.markOrderReady(7L, 20L));

        assertNull(order.getPin());
        verify(orderPersistencePort, never()).updateOrder(any());
        verifyNoInteractions(smsNotificationPort);
    }

    @Test
    void markOrderReady_shouldThrow_whenClientDoesNotExist() {
        Order order = orderInPreparation(7L);
        when(orderPersistencePort.findOrderById(20L)).thenReturn(order);
        when(userClientPort.findUserById(5L)).thenReturn(Optional.empty());

        assertThrows(ClientNotFoundException.class, () -> orderUseCase.markOrderReady(7L, 20L));

        assertEquals(OrderStateType.EN_PREPARACION, order.getState());
        verify(orderPersistencePort, never()).updateOrder(any());
    }

    @Test
    void markOrderReady_shouldPropagateTheFailure_whenTheSmsCannotBeSent() {
        Order order = orderInPreparation(7L);
        when(orderPersistencePort.findOrderById(20L)).thenReturn(order);
        when(userClientPort.findUserById(5L)).thenReturn(Optional.of(clientWithPhone()));
        doThrow(new MessagingServiceUnavailableException()).when(smsNotificationPort).sendSms(any(), any());

        assertThrows(MessagingServiceUnavailableException.class, () -> orderUseCase.markOrderReady(7L, 20L));
    }

    private Order readyOrder(Long idRestaurant, String pin) {
        Order order = storedOrder(idRestaurant, OrderStateType.LISTO, 8L);
        order.setPin(pin);
        return order;
    }

    @Test
    void deliverOrder_shouldSetDeliveredState_whenPinMatches() {
        Order order = readyOrder(1L, "123456");
        order.setIdClient(5L);
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(7L)).thenReturn(1L);
        when(orderPersistencePort.findOrderById(20L)).thenReturn(order);
        when(userClientPort.findUserById(5L)).thenReturn(Optional.of(clientWithEmail()));
        when(authenticatedUserPort.getEmail()).thenReturn("employee@mail.com");

        Order result = orderUseCase.deliverOrder(7L, 20L, "123456");

        OrderTrace trace = capturedTrace();
        assertEquals("LISTO", trace.getPreviousState());
        assertEquals("ENTREGADO", trace.getNewState());
        assertEquals("client@mail.com", trace.getClientEmail());
        assertEquals(7L, trace.getIdEmployee());
        assertEquals("employee@mail.com", trace.getEmployeeEmail());

        assertSame(order, result);
        assertEquals(OrderStateType.ENTREGADO, result.getState());
        verify(orderPersistencePort).updateOrder(order);
    }

    @Test
    void deliverOrder_shouldThrow_whenPinDoesNotMatch() {
        Order order = readyOrder(1L, "123456");
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(7L)).thenReturn(1L);
        when(orderPersistencePort.findOrderById(20L)).thenReturn(order);

        assertThrows(InvalidPinException.class, () -> orderUseCase.deliverOrder(7L, 20L, "654321"));

        assertEquals(OrderStateType.LISTO, order.getState());
        verify(orderPersistencePort, never()).updateOrder(any());
    }

    @Test
    void deliverOrder_shouldThrow_whenPinIsNull() {
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(7L)).thenReturn(1L);
        when(orderPersistencePort.findOrderById(20L)).thenReturn(readyOrder(1L, "123456"));

        assertThrows(InvalidPinException.class, () -> orderUseCase.deliverOrder(7L, 20L, null));

        verify(orderPersistencePort, never()).updateOrder(any());
    }

    @Test
    void deliverOrder_shouldThrow_whenOrderBelongsToAnotherRestaurant() {
        Order order = readyOrder(2L, "123456");
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(7L)).thenReturn(1L);
        when(orderPersistencePort.findOrderById(20L)).thenReturn(order);

        assertThrows(OrderNotFromRestaurantException.class, () -> orderUseCase.deliverOrder(7L, 20L, "123456"));

        assertEquals(OrderStateType.LISTO, order.getState());
        verify(orderPersistencePort, never()).updateOrder(any());
    }

    @Test
    void deliverOrder_shouldThrow_whenOrderIsNotReady() {
        Order order = storedOrder(1L, OrderStateType.EN_PREPARACION, 8L);
        order.setPin("123456");
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(7L)).thenReturn(1L);
        when(orderPersistencePort.findOrderById(20L)).thenReturn(order);

        assertThrows(OrderNotReadyException.class, () -> orderUseCase.deliverOrder(7L, 20L, "123456"));

        verify(orderPersistencePort, never()).updateOrder(any());
    }

    @Test
    void deliverOrder_shouldThrow_whenOrderIsAlreadyDelivered() {
        Order order = storedOrder(1L, OrderStateType.ENTREGADO, 8L);
        order.setPin("123456");
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(7L)).thenReturn(1L);
        when(orderPersistencePort.findOrderById(20L)).thenReturn(order);

        assertThrows(OrderNotReadyException.class, () -> orderUseCase.deliverOrder(7L, 20L, "123456"));

        assertEquals(OrderStateType.ENTREGADO, order.getState());
        verify(orderPersistencePort, never()).updateOrder(any());
    }

    @Test
    void deliverOrder_shouldThrow_whenOrderDoesNotExist() {
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(7L)).thenReturn(1L);
        when(orderPersistencePort.findOrderById(20L)).thenThrow(new OrderNotFoundException());

        assertThrows(OrderNotFoundException.class, () -> orderUseCase.deliverOrder(7L, 20L, "123456"));
    }

    @Test
    void deliverOrder_shouldThrow_whenEmployeeDoesNotBelongToAnyRestaurant() {
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(7L))
                .thenThrow(new EmployeeNotAssignedToRestaurantException());

        assertThrows(EmployeeNotAssignedToRestaurantException.class, () -> orderUseCase.deliverOrder(7L, 20L, "123456"));

        verifyNoInteractions(orderPersistencePort);
    }

    private Order clientOrder(Long idClient, OrderStateType state) {
        Order order = storedOrder(1L, state, null);
        order.setIdClient(idClient);
        return order;
    }

    @Test
    void cancelOrder_shouldSetCancelledState_whenOrderIsPendingAndBelongsToTheClient() {
        Order order = clientOrder(5L, OrderStateType.PENDIENTE);
        when(orderPersistencePort.findOrderById(20L)).thenReturn(order);
        when(authenticatedUserPort.getEmail()).thenReturn("client@mail.com");

        Order result = orderUseCase.cancelOrder(5L, 20L);

        OrderTrace trace = capturedTrace();
        assertEquals("PENDIENTE", trace.getPreviousState());
        assertEquals("CANCELADO", trace.getNewState());
        assertEquals("client@mail.com", trace.getClientEmail());
        assertNull(trace.getIdEmployee());
        assertNull(trace.getEmployeeEmail());

        assertSame(order, result);
        assertEquals(OrderStateType.CANCELADO, result.getState());
        verify(orderPersistencePort).updateOrder(order);
    }

    @Test
    void cancelOrder_shouldThrow_whenOrderBelongsToAnotherClient() {
        Order order = clientOrder(6L, OrderStateType.PENDIENTE);
        when(orderPersistencePort.findOrderById(20L)).thenReturn(order);

        assertThrows(OrderNotFromClientException.class, () -> orderUseCase.cancelOrder(5L, 20L));

        assertEquals(OrderStateType.PENDIENTE, order.getState());
        verify(orderPersistencePort, never()).updateOrder(any());
    }

    @Test
    void cancelOrder_shouldCheckOwnershipBeforeState() {
        when(orderPersistencePort.findOrderById(20L)).thenReturn(clientOrder(6L, OrderStateType.EN_PREPARACION));

        assertThrows(OrderNotFromClientException.class, () -> orderUseCase.cancelOrder(5L, 20L));
    }

    @Test
    void cancelOrder_shouldThrow_forEveryStateDifferentFromPending() {
        for (OrderStateType state : List.of(OrderStateType.EN_PREPARACION, OrderStateType.LISTO,
                OrderStateType.ENTREGADO, OrderStateType.CANCELADO)) {
            Order order = clientOrder(5L, state);
            when(orderPersistencePort.findOrderById(20L)).thenReturn(order);

            assertThrows(OrderCannotBeCancelledException.class, () -> orderUseCase.cancelOrder(5L, 20L));

            assertEquals(state, order.getState());
        }
        verify(orderPersistencePort, never()).updateOrder(any());
    }

    @Test
    void cancelOrder_shouldThrow_whenOrderDoesNotExist() {
        when(orderPersistencePort.findOrderById(20L)).thenThrow(new OrderNotFoundException());

        assertThrows(OrderNotFoundException.class, () -> orderUseCase.cancelOrder(5L, 20L));

        verify(orderPersistencePort, never()).updateOrder(any());
    }

    private User clientWithEmail() {
        User client = new User();
        client.setId(5L);
        client.setEmail("client@mail.com");
        return client;
    }

    private OrderTrace capturedTrace() {
        ArgumentCaptor<OrderTrace> captor = ArgumentCaptor.forClass(OrderTrace.class);
        verify(traceabilityPort).register(captor.capture());
        return captor.getValue();
    }

    @Test
    void assignOrder_shouldThrow_whenTheClientDoesNotExist() {
        Order order = storedOrder(1L, OrderStateType.PENDIENTE, null);
        order.setIdClient(5L);
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(7L)).thenReturn(1L);
        when(orderPersistencePort.findOrderById(20L)).thenReturn(order);
        when(userClientPort.findUserById(5L)).thenReturn(Optional.empty());

        assertThrows(ClientNotFoundException.class, () -> orderUseCase.assignOrder(7L, 20L));

        assertEquals(OrderStateType.PENDIENTE, order.getState());
        verify(orderPersistencePort, never()).updateOrder(any());
        verifyNoInteractions(traceabilityPort);
    }

    @Test
    void assignOrder_shouldPropagateTheFailure_whenTheTraceCannotBeRegistered() {
        Order order = storedOrder(1L, OrderStateType.PENDIENTE, null);
        order.setIdClient(5L);
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(7L)).thenReturn(1L);
        when(orderPersistencePort.findOrderById(20L)).thenReturn(order);
        when(userClientPort.findUserById(5L)).thenReturn(Optional.of(clientWithEmail()));
        doThrow(new TraceabilityServiceUnavailableException()).when(traceabilityPort).register(any());

        assertThrows(TraceabilityServiceUnavailableException.class, () -> orderUseCase.assignOrder(7L, 20L));
    }

    @Test
    void markOrderReady_shouldNotSendTheSms_whenTheTraceCannotBeRegistered() {
        Order order = orderInPreparation(7L);
        when(orderPersistencePort.findOrderById(20L)).thenReturn(order);
        when(userClientPort.findUserById(5L)).thenReturn(Optional.of(clientWithPhone()));
        doThrow(new TraceabilityServiceUnavailableException()).when(traceabilityPort).register(any());

        assertThrows(TraceabilityServiceUnavailableException.class, () -> orderUseCase.markOrderReady(7L, 20L));

        verifyNoInteractions(smsNotificationPort);
    }

    @Test
    void deliverOrder_shouldThrow_whenTheClientDoesNotExist() {
        Order order = readyOrder(1L, "123456");
        order.setIdClient(5L);
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(7L)).thenReturn(1L);
        when(orderPersistencePort.findOrderById(20L)).thenReturn(order);
        when(userClientPort.findUserById(5L)).thenReturn(Optional.empty());

        assertThrows(ClientNotFoundException.class, () -> orderUseCase.deliverOrder(7L, 20L, "123456"));

        assertEquals(OrderStateType.LISTO, order.getState());
        verify(orderPersistencePort, never()).updateOrder(any());
    }

    @Test
    void cancelOrder_shouldPropagateTheFailure_whenTheTraceCannotBeRegistered() {
        when(orderPersistencePort.findOrderById(20L)).thenReturn(clientOrder(5L, OrderStateType.PENDIENTE));
        doThrow(new TraceabilityServiceUnavailableException()).when(traceabilityPort).register(any());

        assertThrows(TraceabilityServiceUnavailableException.class, () -> orderUseCase.cancelOrder(5L, 20L));
    }
}
