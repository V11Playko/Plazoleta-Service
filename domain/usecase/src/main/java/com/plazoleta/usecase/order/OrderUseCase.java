package com.plazoleta.usecase.order;

import com.plazoleta.model.dish.Dish;
import com.plazoleta.model.dish.gateways.IDishPersistencePort;
import com.plazoleta.model.exception.ClientHasActiveOrderException;
import com.plazoleta.model.exception.ClientNotFoundException;
import com.plazoleta.model.exception.DishNotAvailableException;
import com.plazoleta.model.exception.InvalidPinException;
import com.plazoleta.model.exception.OrderAlreadyAssignedException;
import com.plazoleta.model.exception.OrderCannotBeCancelledException;
import com.plazoleta.model.exception.OrderNotAssignedToEmployeeException;
import com.plazoleta.model.exception.OrderNotFromClientException;
import com.plazoleta.model.exception.OrderNotFromRestaurantException;
import com.plazoleta.model.exception.OrderNotInPreparationException;
import com.plazoleta.model.exception.OrderNotReadyException;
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
import com.plazoleta.usecase.api.IOrderServicePort;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;

public class OrderUseCase implements IOrderServicePort {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int PIN_BOUND = 1_000_000;

    private final IOrderPersistencePort orderPersistencePort;
    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final IDishPersistencePort dishPersistencePort;
    private final IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort;
    private final IUserClientPort userClientPort;
    private final ISmsNotificationPort smsNotificationPort;
    private final ITraceabilityPort traceabilityPort;
    private final IAuthenticatedUserPort authenticatedUserPort;

    public OrderUseCase(IOrderPersistencePort orderPersistencePort, IRestaurantPersistencePort restaurantPersistencePort, IDishPersistencePort dishPersistencePort, IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort, IUserClientPort userClientPort, ISmsNotificationPort smsNotificationPort, ITraceabilityPort traceabilityPort, IAuthenticatedUserPort authenticatedUserPort) {
        this.orderPersistencePort = orderPersistencePort;
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.dishPersistencePort = dishPersistencePort;
        this.restaurantEmployeePersistencePort = restaurantEmployeePersistencePort;
        this.userClientPort = userClientPort;
        this.smsNotificationPort = smsNotificationPort;
        this.traceabilityPort = traceabilityPort;
        this.authenticatedUserPort = authenticatedUserPort;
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
        registerTrace(order, null, authenticatedUserPort.getEmail(), null, null);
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

        String clientEmail = findClientEmail(order);

        order.setIdChef(idEmployee);
        order.setState(OrderStateType.EN_PREPARACION);
        orderPersistencePort.updateOrder(order);
        registerTrace(order, OrderStateType.PENDIENTE, clientEmail, idEmployee, authenticatedUserPort.getEmail());
        return order;
    }

    @Override
    public Order markOrderReady(Long idEmployee, Long idOrder) {
        Order order = orderPersistencePort.findOrderById(idOrder);

        if (!idEmployee.equals(order.getIdChef())) {
            throw new OrderNotAssignedToEmployeeException();
        }
        if (order.getState() != OrderStateType.EN_PREPARACION) {
            throw new OrderNotInPreparationException();
        }
        User client = userClientPort.findUserById(order.getIdClient())
                .orElseThrow(ClientNotFoundException::new);

        String pin = generatePin();
        order.setPin(pin);
        order.setState(OrderStateType.LISTO);
        orderPersistencePort.updateOrder(order);
        registerTrace(order, OrderStateType.EN_PREPARACION, client.getEmail(), idEmployee,
                authenticatedUserPort.getEmail());

        smsNotificationPort.sendSms(client.getPhone(),
                "Plazoleta: su pedido #" + order.getId() + " esta listo. Use el PIN " + pin + " para reclamarlo.");
        return order;
    }

    @Override
    public Order deliverOrder(Long idEmployee, Long idOrder, String pin) {
        Long idRestaurant = restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(idEmployee);
        Order order = orderPersistencePort.findOrderById(idOrder);

        if (!order.getRestaurant().getId().equals(idRestaurant)) {
            throw new OrderNotFromRestaurantException();
        }
        if (order.getState() != OrderStateType.LISTO) {
            throw new OrderNotReadyException();
        }
        if (pin == null || !pin.equals(order.getPin())) {
            throw new InvalidPinException();
        }

        String clientEmail = findClientEmail(order);

        order.setState(OrderStateType.ENTREGADO);
        orderPersistencePort.updateOrder(order);
        registerTrace(order, OrderStateType.LISTO, clientEmail, idEmployee, authenticatedUserPort.getEmail());
        return order;
    }

    @Override
    public Order cancelOrder(Long idClient, Long idOrder) {
        Order order = orderPersistencePort.findOrderById(idOrder);

        if (!idClient.equals(order.getIdClient())) {
            throw new OrderNotFromClientException();
        }
        if (order.getState() != OrderStateType.PENDIENTE) {
            throw new OrderCannotBeCancelledException();
        }

        order.setState(OrderStateType.CANCELADO);
        orderPersistencePort.updateOrder(order);
        registerTrace(order, OrderStateType.PENDIENTE, authenticatedUserPort.getEmail(), null, null);
        return order;
    }

    private String findClientEmail(Order order) {
        return userClientPort.findUserById(order.getIdClient())
                .orElseThrow(ClientNotFoundException::new)
                .getEmail();
    }

    private void registerTrace(Order order, OrderStateType previousState, String clientEmail,
                               Long idEmployee, String employeeEmail) {
        OrderTrace trace = new OrderTrace();
        trace.setIdOrder(order.getId());
        trace.setIdClient(order.getIdClient());
        trace.setClientEmail(clientEmail);
        trace.setPreviousState(previousState == null ? null : previousState.name());
        trace.setNewState(order.getState().name());
        trace.setIdEmployee(idEmployee);
        trace.setEmployeeEmail(employeeEmail);
        traceabilityPort.register(trace);
    }

    private String generatePin() {
        return String.format("%06d", SECURE_RANDOM.nextInt(PIN_BOUND));
    }
}
