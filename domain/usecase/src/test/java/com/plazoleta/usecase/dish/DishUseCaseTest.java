package com.plazoleta.usecase.dish;

import com.plazoleta.model.dish.Dish;
import com.plazoleta.model.dish.gateways.IDishPersistencePort;
import com.plazoleta.model.exception.DishNotFoundException;
import com.plazoleta.model.exception.RestaurantNotFoundException;
import com.plazoleta.model.exception.UserIsNotOwnerException;
import com.plazoleta.model.restaurant.Restaurant;
import com.plazoleta.model.restaurant.gateways.IRestaurantPersistencePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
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

    private Restaurant restaurant() {
        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Restaurant 1");
        restaurant.setIdOwner(5L);
        return restaurant;
    }

    private Dish dish() {
        Dish dish = new Dish();
        dish.setId(1L);
        dish.setName("Mani");
        dish.setRestaurant(restaurant());
        dish.setDescription("Sabroso");
        dish.setPrice(15L);
        dish.setActive(true);
        return dish;
    }

    @Test
    void createDish_shouldSaveDish_whenUserIsOwner() {
        Dish dish = dish();
        Restaurant savedRestaurant = restaurant();
        when(restaurantPersistencePort.findRestaurantById(1L)).thenReturn(savedRestaurant);

        dishUseCase.createDish(dish, 5L);

        assertTrue(dish.isActive());
        assertSame(savedRestaurant, dish.getRestaurant());
        verify(dishPersistencePort).createDish(dish);
    }

    @Test
    void createDish_shouldThrowRestaurantNotFoundException_whenRestaurantDoesNotExist() {
        Dish dish = dish();
        when(restaurantPersistencePort.findRestaurantById(restaurant().getId())).thenThrow(new RestaurantNotFoundException());

        assertThrows(RestaurantNotFoundException.class, () -> dishUseCase.createDish(dish, 5L));

        verify(dishPersistencePort, never()).createDish(any());
    }

    @Test
    void createDish_shouldThrowUserIsNotOwnerException_whenUserIsNotRestaurantOwner() {
        Dish dish = dish();
        Restaurant savedRestaurant = restaurant();
        savedRestaurant.setIdOwner(9L);
        when(restaurantPersistencePort.findRestaurantById(1L)).thenReturn(savedRestaurant);

        assertThrows(UserIsNotOwnerException.class, () -> dishUseCase.createDish(dish, 5L));

        verify(dishPersistencePort, never()).createDish(any());
    }

    @Test
    void updateDish_shouldChangeOnlyDescriptionAndPrice_whenUserIsOwner() {
        Dish storedDish = dish();
        Dish request = new Dish();
        request.setId(1L);
        request.setDescription("Muy sabroso");
        request.setPrice(20L);
        request.setName("Arepa huevo");
        when(dishPersistencePort.getDishById(1L)).thenReturn(storedDish);

        dishUseCase.updateDish(request, 5L);

        assertEquals("Muy sabroso", storedDish.getDescription());
        assertEquals(20L, storedDish.getPrice());
        assertEquals("Mani", storedDish.getName());
        verify(dishPersistencePort).updateDish(storedDish);
    }

    @Test
    void updateDish_shouldThrowDishNotFoundException_whenDishDoesNotExist() {
        Dish updatedDish = new Dish();
        updatedDish.setId(11L);
        when(dishPersistencePort.getDishById(11L)).thenThrow(new DishNotFoundException());

        assertThrows(DishNotFoundException.class, () -> dishUseCase.updateDish(updatedDish, 5L));

        verify(dishPersistencePort, never()).updateDish(any());
    }

    @Test
    void  updateDish_shouldThrowUserIsNotOwnerException_whenUserIsNotOwner() {
        Dish storedDish = dish();
        storedDish.getRestaurant().setIdOwner(32L);
        Dish request = new Dish();
        request.setId(1L);
        request.setDescription("Muy sabroso");
        request.setPrice(20L);
        when(dishPersistencePort.getDishById(1L)).thenReturn(storedDish);

        assertThrows(UserIsNotOwnerException.class, () -> dishUseCase.updateDish(request, 5L));

        verify(dishPersistencePort, never()).updateDish(any());
        assertEquals("Sabroso", storedDish.getDescription());
    }

    @Test
    void updateDishState_shouldChangeOnlyState_whenUserIsOwner() {
        Dish storedDish = dish();
        Dish request = new Dish();
        request.setId(1L);
        request.setActive(false);
        when(dishPersistencePort.getDishById(1L)).thenReturn(storedDish);

        dishUseCase.updateDishState(request, 5L);

        assertFalse(storedDish.isActive());
        assertEquals("Mani", storedDish.getName());
        verify(dishPersistencePort).updateDishState(storedDish);
    }

    @Test
    void updateDishState_shouldThrowUserIsNotOwnerException_whenUserIsNotOwner() {
        Dish storedDish = dish();
        storedDish.getRestaurant().setIdOwner(32L);
        Dish request = new Dish();
        request.setId(1L);
        request.setActive(false);
        when(dishPersistencePort.getDishById(1L)).thenReturn(storedDish);

        assertThrows(UserIsNotOwnerException.class, () -> dishUseCase.updateDishState(request, 5L));

        assertTrue(storedDish.isActive());
        verify(dishPersistencePort, never()).updateDishState(any());
    }

    @Test
    void getDishById_shouldReturnDish() {
        Dish storedDish = dish();
        when(dishPersistencePort.getDishById(1L)).thenReturn(storedDish);

        Dish result = dishUseCase.getDishById(1L);

        assertSame(storedDish, result);
        verify(dishPersistencePort).getDishById(1L);
    }

    @Test
    void getDishesByRestaurantId_shouldReturnDichesByRestaurant() {
        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);
        List<Dish> expected = List.of(dish());
        when(restaurantPersistencePort.findRestaurantById(1L)).thenReturn(restaurant);
        when(dishPersistencePort.getDishesCategorizedByRestaurant(1L, 2L, 0, 10)).thenReturn(expected);

        List<Dish> result = dishUseCase.getDishesByRestaurant(1L, 2L, 0, 10);

        assertSame(expected, result);
        verify(dishPersistencePort).getDishesCategorizedByRestaurant(1L, 2L, 0, 10);
    }

    @Test
    void getDishesByRestaurant_shouldWorkWithoutCategory() {
        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);
        List<Dish> expected = List.of(dish());

        when(restaurantPersistencePort.findRestaurantById(1L)).thenReturn(restaurant);
        when(dishPersistencePort.getDishesCategorizedByRestaurant(1L, null, 0, 10)).thenReturn(expected);

        List<Dish> result = dishUseCase.getDishesByRestaurant(1L, null, 0, 10);

        assertSame(expected, result);
    }
}