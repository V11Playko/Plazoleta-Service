package com.plazoleta.usecase.restaurant;

import com.plazoleta.model.exception.OwnerNotFoundException;
import com.plazoleta.model.exception.UserIsNotOwnerException;
import com.plazoleta.model.exception.UserServiceUnavailableException;
import com.plazoleta.model.restaurant.Restaurant;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantUseCaseTest {

    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;

    @Mock
    private IUserClientPort userClientPort;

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
}