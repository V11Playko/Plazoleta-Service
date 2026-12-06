package com.plazoleta.usecase.dish;

import com.plazoleta.model.dish.Dish;
import com.plazoleta.model.dish.gateways.IDishPersistencePort;
import com.plazoleta.model.exception.RestaurantNotFoundException;
import com.plazoleta.model.exception.UserIsNotOwnerException;
import com.plazoleta.model.restaurant.Restaurant;
import com.plazoleta.model.restaurant.gateways.IRestaurantPersistencePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DishUseCaseTest {

    @Mock
    private IDishPersistencePort dishPersistencePort;

    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;

    @InjectMocks
    private DishUseCase dishUseCase;


    private Dish dish() {
        Dish dish = new Dish();
        dish.setId(1L);
        dish.setName("Mani");
        dish.setRestaurant(restaurant());
        return dish;
    }


    private Restaurant restaurant() {
        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Restaurant 1");
        restaurant.setIdOwner(5L);
        return restaurant;
    }

    @Test
    void createDish_shouldSaveDish_whenUserIsOwner() {
        Dish dish = dish();
        Restaurant savedRestaurant = restaurant();
        when(restaurantPersistencePort.findRestaurantById(1L)).thenReturn(savedRestaurant);

        dishUseCase.createDish(dish);

        assertTrue(dish.isActive());
        assertSame(savedRestaurant, dish.getRestaurant());
        verify(dishPersistencePort).createDish(dish);
    }

    @Test
    void createDish_shouldThrowRestaurantNotFoundException_whenRestaurantDoesNotExist() {
        Dish dish = dish();
        when(restaurantPersistencePort.findRestaurantById(restaurant().getId())).thenThrow(new RestaurantNotFoundException());

        assertThrows(RestaurantNotFoundException.class, () -> dishUseCase.createDish(dish));

        verify(dishPersistencePort, never()).createDish(any());
    }

    @Test
    void createDish_shouldThrowUserIsNotOwnerException_whenUserIsNotRestaurantOwner() {
        Dish dish = dish();
        Restaurant savedRestaurant = restaurant();
        savedRestaurant.setIdOwner(9L);
        when(restaurantPersistencePort.findRestaurantById(1L)).thenReturn(savedRestaurant);

        assertThrows(UserIsNotOwnerException.class, () -> dishUseCase.createDish(dish));

        verify(dishPersistencePort, never()).createDish(any());
    }
}