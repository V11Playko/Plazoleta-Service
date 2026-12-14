package com.plazoleta.api.config;

public class Constants {

    public static final String RESPONSE_MESSAGE_KEY = "message";
    public static final String RESTAURANT_CREATED_MESSAGE = "Restaurant created successfully";
    public static final String RESPONSE_ERROR_MESSAGE_KEY = "error";
    public static final String OWNER_NOT_FOUND_MESSAGE = "Owner not found";
    public static final String USER_IS_NOT_OWNER_MESSAGE = "User is not owner";
    public static final String USER_SERVICE_UNVAILABLE_MESSAGE = "User service unavailable.";
    public static final String DISH_CREATED_MESSAGE =  "Dish created successfully";
    public static final String RESTAURANT_NOT_FOUND_MESSAGE =  "Restaurant not found";
    public static final String DISH_NOT_FOUND_MESSAGE =  "Dish not found";
    public static final String UNAUTHORIZED_MESSAGE = "Unauthorized";
    public static final String FORBIDDEN_MESSAGE = "Forbidden";
    public static final String ORDER_CREATED_MESSAGE = "Order created successfully";
    public static final String CLIENT_HAS_ACTIVE_ORDER_MESSAGE = "Client already has an order in progress";
    public static final String DISH_NOT_AVAILABLE_MESSAGE = "Dish not available in this restaurant";
    public static final String EMPLOYEE_NOT_ASSIGNED_MESSAGE = "Employee does not belong to any restaurant";
    public static final String EMPLOYEE_ASSIGNED_MESSAGE = "Employee assigned successfully";
    public static final String EMPLOYEE_NOT_FOUND_MESSAGE = "Employee not found";
    public static final String USER_IS_NOT_EMPLOYEE_MESSAGE = "User is not employee";
    public static final String EMPLOYEE_ALREADY_ASSIGNED_MESSAGE = "Employee already belongs to a restaurant";
    public static final String ORDER_NOT_FOUND_MESSAGE = "Order not found";
    public static final String ORDER_ALREADY_ASSIGNED_MESSAGE = "Order is already assigned";
    public static final String ORDER_NOT_FROM_RESTAURANT_MESSAGE = "Order belongs to another restaurant";
    public static final String ORDER_NOT_ASSIGNED_TO_EMPLOYEE_MESSAGE = "Order is not assigned to this employee";
    public static final String ORDER_NOT_IN_PREPARATION_MESSAGE = "Only orders in preparation can be marked as ready";
    public static final String ORDER_NOT_READY_MESSAGE = "Only orders that are ready can be delivered";
    public static final String INVALID_PIN_MESSAGE = "The PIN is incorrect";
    public static final String ORDER_NOT_FROM_CLIENT_MESSAGE = "You can only cancel your own orders";
    public static final String ORDER_CANNOT_BE_CANCELLED_MESSAGE = "Sorry, your order is already in preparation and cannot be canceled";
    public static final String TRACEABILITY_SERVICE_UNAVAILABLE_MESSAGE = "Traceability service unavailable. The order change could not be registered.";
    public static final String CLIENT_NOT_FOUND_MESSAGE = "Client not found";
    public static final String MESSAGING_SERVICE_UNAVAILABLE_MESSAGE = "Messaging service unavailable. The client could not be notified.";

}
