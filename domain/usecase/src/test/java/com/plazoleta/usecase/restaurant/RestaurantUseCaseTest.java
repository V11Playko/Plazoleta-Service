package com.plazoleta.usecase.restaurant;

import com.plazoleta.model.exception.EmployeeAlreadyAssignedException;
import com.plazoleta.model.exception.EmployeeNotFoundException;
import com.plazoleta.model.exception.OwnerNotFoundException;
import com.plazoleta.model.exception.RestaurantNotFoundException;
import com.plazoleta.model.exception.UserIsNotEmployeeException;
import com.plazoleta.model.exception.UserIsNotOwnerException;
import com.plazoleta.model.exception.UserServiceUnavailableException;
import com.plazoleta.model.restaurant.Restaurant;
import com.plazoleta.model.restaurant.gateways.IRestaurantEmployeePersistencePort;
import com.plazoleta.model.restaurant.gateways.IRestaurantPersistencePort;
import com.plazoleta.model.user.User;
import com.plazoleta.model.user.gateways.IUserClientPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantUseCaseTest {

    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;

    @Mock
    private IUserClientPort userClientPort;

    @Mock
    private IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort;

    @InjectMocks
    private RestaurantUseCase restaurantUseCase;

    private Restaurant restaurant() {
        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Restaurant 1");
        restaurant.setIdOwner(5L);
        return restaurant;
    }

    private User owner() {
        User user = new User();
        user.setId(5L);
        user.setName("owner");
        user.setEmail("owner@email.com");
        user.setRoleName("ROLE_OWNER");
        return user;
    }

    private User employee() {
        User user = new User();
        user.setId(9L);
        user.setName("employee");
        user.setEmail("employee@email.com");
        user.setRoleName("ROLE_EMPLOYEE");
        return user;
    }

    @Test
    void createRestaurant_shouldSaveRestaurant_whenUserIsOwner() {
        Restaurant restaurant = restaurant();
        when(userClientPort.findUserById(restaurant.getIdOwner())).thenReturn(Optional.of(owner()));

        restaurantUseCase.createRestaurant(restaurant);

        verify(restaurantPersistencePort).createRestaurant(restaurant);
    }

    @Test
    void createRestaurant_shouldThrowOwnerNotFoundException_whenUserDoesNotExist() {
        Restaurant restaurant = restaurant();
        when(userClientPort.findUserById(5L)).thenReturn(Optional.empty());

        assertThrows(OwnerNotFoundException.class, () -> restaurantUseCase.createRestaurant(restaurant));

        verify(restaurantPersistencePort, never()).createRestaurant(restaurant);
    }

    @Test
    void createRestaurant_shouldThrowUserIsNotOwnerException_whenUserIsNotOwner() {
        Restaurant restaurant = restaurant();
        User client = owner();
        client.setRoleName("ROLE_CLIENT");
        when(userClientPort.findUserById(5L)).thenReturn(Optional.of(client));

        assertThrows(UserIsNotOwnerException.class, () -> restaurantUseCase.createRestaurant(restaurant));

        verify(restaurantPersistencePort, never()).createRestaurant(any());
    }

    @Test
    void createRestaurant_shouldThrowUserServiceUnavailableException_whenUserServiceIsUnavailable() {
        Restaurant restaurant = restaurant();
        when(userClientPort.findUserById(5L)).thenThrow(new UserServiceUnavailableException());

        assertThrows(UserServiceUnavailableException.class, () -> restaurantUseCase.createRestaurant(restaurant));

        verify(restaurantPersistencePort, never()).createRestaurant(any());
    }

    @Test
    void getAllRestaurants_shouldReturnAllRestaurants() {
        List<Restaurant> restaurants = new ArrayList<>();
        when(restaurantPersistencePort.getAllRestaurants(0, 10)).thenReturn(restaurants);

        List<Restaurant> result = restaurantUseCase.getAllRestaurants(0, 10);

        assertSame(restaurants, result);
    }

    @Test
    void assignEmployee_shouldAssignEmployee_whenEverythingIsValid() {
        when(restaurantPersistencePort.findRestaurantById(1L)).thenReturn(restaurant());
        when(userClientPort.findUserById(9L)).thenReturn(Optional.of(employee()));
        when(restaurantEmployeePersistencePort.isEmployeeAssigned(9L)).thenReturn(false);

        restaurantUseCase.assignEmployee(1L, 9L, 5L);

        verify(restaurantEmployeePersistencePort).assignEmployee(1L, 9L);
    }

    @Test
    void assignEmployee_shouldThrowRestaurantNotFoundException_whenRestaurantDoesNotExist() {
        when(restaurantPersistencePort.findRestaurantById(1L)).thenThrow(new RestaurantNotFoundException());

        assertThrows(RestaurantNotFoundException.class, () -> restaurantUseCase.assignEmployee(1L, 9L, 5L));

        verifyNoInteractions(userClientPort, restaurantEmployeePersistencePort);
    }

    @Test
    void assignEmployee_shouldThrowUserIsNotOwnerException_whenRestaurantBelongsToAnotherOwner() {
        when(restaurantPersistencePort.findRestaurantById(1L)).thenReturn(restaurant());

        assertThrows(UserIsNotOwnerException.class, () -> restaurantUseCase.assignEmployee(1L, 9L, 99L));

        verifyNoInteractions(userClientPort, restaurantEmployeePersistencePort);
    }

    @Test
    void assignEmployee_shouldThrowEmployeeNotFoundException_whenEmployeeDoesNotExist() {
        when(restaurantPersistencePort.findRestaurantById(1L)).thenReturn(restaurant());
        when(userClientPort.findUserById(9L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> restaurantUseCase.assignEmployee(1L, 9L, 5L));

        verifyNoInteractions(restaurantEmployeePersistencePort);
    }

    @Test
    void assignEmployee_shouldThrowUserIsNotEmployeeException_whenUserIsNotEmployee() {
        User client = employee();
        client.setRoleName("ROLE_CLIENT");
        when(restaurantPersistencePort.findRestaurantById(1L)).thenReturn(restaurant());
        when(userClientPort.findUserById(9L)).thenReturn(Optional.of(client));

        assertThrows(UserIsNotEmployeeException.class, () -> restaurantUseCase.assignEmployee(1L, 9L, 5L));

        verifyNoInteractions(restaurantEmployeePersistencePort);
    }

    @Test
    void assignEmployee_shouldThrowEmployeeAlreadyAssignedException_whenEmployeeHasRestaurant() {
        when(restaurantPersistencePort.findRestaurantById(1L)).thenReturn(restaurant());
        when(userClientPort.findUserById(9L)).thenReturn(Optional.of(employee()));
        when(restaurantEmployeePersistencePort.isEmployeeAssigned(9L)).thenReturn(true);

        assertThrows(EmployeeAlreadyAssignedException.class, () -> restaurantUseCase.assignEmployee(1L, 9L, 5L));

        verify(restaurantEmployeePersistencePort, never()).assignEmployee(any(), any());
    }
}