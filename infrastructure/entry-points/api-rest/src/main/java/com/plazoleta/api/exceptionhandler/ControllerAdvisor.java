package com.plazoleta.api.exceptionhandler;


import com.plazoleta.model.exception.ClientHasActiveOrderException;
import com.plazoleta.model.exception.ClientNotFoundException;
import com.plazoleta.model.exception.MessagingServiceUnavailableException;
import com.plazoleta.model.exception.TraceabilityServiceUnavailableException;
import com.plazoleta.model.exception.OrderNotAssignedToEmployeeException;
import com.plazoleta.model.exception.OrderNotInPreparationException;
import com.plazoleta.model.exception.OrderNotReadyException;
import com.plazoleta.model.exception.OrderNotFromClientException;
import com.plazoleta.model.exception.OrderCannotBeCancelledException;
import com.plazoleta.model.exception.InvalidPinException;
import com.plazoleta.model.exception.DishNotAvailableException;
import com.plazoleta.model.exception.EmployeeAlreadyAssignedException;
import com.plazoleta.model.exception.EmployeeNotAssignedToRestaurantException;
import com.plazoleta.model.exception.EmployeeNotFoundException;
import com.plazoleta.model.exception.OrderAlreadyAssignedException;
import com.plazoleta.model.exception.OrderNotFoundException;
import com.plazoleta.model.exception.OrderNotFromRestaurantException;
import com.plazoleta.model.exception.UserIsNotEmployeeException;
import com.plazoleta.model.exception.DishNotFoundException;
import com.plazoleta.model.exception.OwnerNotFoundException;
import com.plazoleta.model.exception.RestaurantNotFoundException;
import com.plazoleta.model.exception.UserIsNotOwnerException;
import com.plazoleta.model.exception.UserServiceUnavailableException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static com.plazoleta.api.config.Constants.*;

@ControllerAdvice
public class ControllerAdvisor {

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, String>> handleConstraintViolationException(ConstraintViolationException ex) {
        Map<String, String> errors = new HashMap<>();

        Set<ConstraintViolation<?>> violations = ex.getConstraintViolations();
        for (ConstraintViolation<?> violation : violations) {
            String fieldName = violation.getPropertyPath().toString();
            String errorMessage = violation.getMessage();
            errors.put(fieldName, errorMessage);
        }

        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            String fieldName = error.getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(OwnerNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleOwnerNotFoundException(
            OwnerNotFoundException ownerNotFoundException) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, OWNER_NOT_FOUND_MESSAGE));
    }

    @ExceptionHandler(UserIsNotOwnerException.class)
    public ResponseEntity<Map<String, String>> handleUserIsNotOwnerException(
            UserIsNotOwnerException userIsNotOwnerException) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, USER_IS_NOT_OWNER_MESSAGE));
    }

    @ExceptionHandler(UserServiceUnavailableException.class)
    public ResponseEntity<Map<String, String>> handleUserServiceUnavailableException(
            UserServiceUnavailableException userServiceUnavailableException) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, USER_SERVICE_UNVAILABLE_MESSAGE));
    }

    @ExceptionHandler(RestaurantNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleRestaurantNotFoundException(
            RestaurantNotFoundException restaurantNotFoundException) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, RESTAURANT_NOT_FOUND_MESSAGE));
    }

    @ExceptionHandler(DishNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleDishNotFoundException(
            DishNotFoundException dishNotFoundException) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, DISH_NOT_FOUND_MESSAGE));
    }

    @ExceptionHandler(ClientHasActiveOrderException.class)
    public ResponseEntity<Map<String, String>> handleClientHasActiveOrderException(
            ClientHasActiveOrderException clientHasActiveOrderException) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, CLIENT_HAS_ACTIVE_ORDER_MESSAGE));
    }

    @ExceptionHandler(DishNotAvailableException.class)
    public ResponseEntity<Map<String, String>> handleDishNotAvailableException(
            DishNotAvailableException dishNotAvailableException) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, DISH_NOT_AVAILABLE_MESSAGE));
    }

    @ExceptionHandler(EmployeeNotAssignedToRestaurantException.class)
    public ResponseEntity<Map<String, String>> handleEmployeeNotAssignedToRestaurantException(
            EmployeeNotAssignedToRestaurantException employeeNotAssignedToRestaurantException) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, EMPLOYEE_NOT_ASSIGNED_MESSAGE));
    }

    @ExceptionHandler(EmployeeNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleEmployeeNotFoundException(
            EmployeeNotFoundException employeeNotFoundException) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, EMPLOYEE_NOT_FOUND_MESSAGE));
    }

    @ExceptionHandler(UserIsNotEmployeeException.class)
    public ResponseEntity<Map<String, String>> handleUserIsNotEmployeeException(
            UserIsNotEmployeeException userIsNotEmployeeException) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, USER_IS_NOT_EMPLOYEE_MESSAGE));
    }

    @ExceptionHandler(EmployeeAlreadyAssignedException.class)
    public ResponseEntity<Map<String, String>> handleEmployeeAlreadyAssignedException(
            EmployeeAlreadyAssignedException employeeAlreadyAssignedException) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, EMPLOYEE_ALREADY_ASSIGNED_MESSAGE));
    }

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleOrderNotFoundException(
            OrderNotFoundException orderNotFoundException) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, ORDER_NOT_FOUND_MESSAGE));
    }

    @ExceptionHandler(OrderAlreadyAssignedException.class)
    public ResponseEntity<Map<String, String>> handleOrderAlreadyAssignedException(
            OrderAlreadyAssignedException orderAlreadyAssignedException) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, ORDER_ALREADY_ASSIGNED_MESSAGE));
    }

    @ExceptionHandler(OrderNotFromRestaurantException.class)
    public ResponseEntity<Map<String, String>> handleOrderNotFromRestaurantException(
            OrderNotFromRestaurantException orderNotFromRestaurantException) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, ORDER_NOT_FROM_RESTAURANT_MESSAGE));
    }

    @ExceptionHandler(OrderNotAssignedToEmployeeException.class)
    public ResponseEntity<Map<String, String>> handleOrderNotAssignedToEmployeeException(
            OrderNotAssignedToEmployeeException orderNotAssignedToEmployeeException) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, ORDER_NOT_ASSIGNED_TO_EMPLOYEE_MESSAGE));
    }

    @ExceptionHandler(OrderNotInPreparationException.class)
    public ResponseEntity<Map<String, String>> handleOrderNotInPreparationException(
            OrderNotInPreparationException orderNotInPreparationException) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, ORDER_NOT_IN_PREPARATION_MESSAGE));
    }

    @ExceptionHandler(OrderNotReadyException.class)
    public ResponseEntity<Map<String, String>> handleOrderNotReadyException(
            OrderNotReadyException orderNotReadyException) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, ORDER_NOT_READY_MESSAGE));
    }

    @ExceptionHandler(InvalidPinException.class)
    public ResponseEntity<Map<String, String>> handleInvalidPinException(
            InvalidPinException invalidPinException) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, INVALID_PIN_MESSAGE));
    }

    @ExceptionHandler(OrderNotFromClientException.class)
    public ResponseEntity<Map<String, String>> handleOrderNotFromClientException(
            OrderNotFromClientException orderNotFromClientException) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, ORDER_NOT_FROM_CLIENT_MESSAGE));
    }

    @ExceptionHandler(OrderCannotBeCancelledException.class)
    public ResponseEntity<Map<String, String>> handleOrderCannotBeCancelledException(
            OrderCannotBeCancelledException orderCannotBeCancelledException) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, ORDER_CANNOT_BE_CANCELLED_MESSAGE));
    }

    @ExceptionHandler(ClientNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleClientNotFoundException(
            ClientNotFoundException clientNotFoundException) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, CLIENT_NOT_FOUND_MESSAGE));
    }

    @ExceptionHandler(TraceabilityServiceUnavailableException.class)
    public ResponseEntity<Map<String, String>> handleTraceabilityServiceUnavailableException(
            TraceabilityServiceUnavailableException traceabilityServiceUnavailableException) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, TRACEABILITY_SERVICE_UNAVAILABLE_MESSAGE));
    }

    @ExceptionHandler(MessagingServiceUnavailableException.class)
    public ResponseEntity<Map<String, String>> handleMessagingServiceUnavailableException(
            MessagingServiceUnavailableException messagingServiceUnavailableException) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, MESSAGING_SERVICE_UNAVAILABLE_MESSAGE));
    }
}
