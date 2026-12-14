package com.plazoleta.usecase.efficiency;

import com.plazoleta.model.efficiency.RestaurantEfficiency;
import com.plazoleta.model.exception.RestaurantNotFoundException;
import com.plazoleta.model.exception.TraceabilityServiceUnavailableException;
import com.plazoleta.model.exception.UserIsNotOwnerException;
import com.plazoleta.model.order.gateway.IOrderPersistencePort;
import com.plazoleta.model.restaurant.Restaurant;
import com.plazoleta.model.restaurant.gateways.IRestaurantPersistencePort;
import com.plazoleta.model.traceability.OrderTime;
import com.plazoleta.model.traceability.gateways.ITraceabilityPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EfficiencyUseCaseTest {

    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;

    @Mock
    private IOrderPersistencePort orderPersistencePort;

    @Mock
    private ITraceabilityPort traceabilityPort;

    @InjectMocks
    private EfficiencyUseCase efficiencyUseCase;

    private Restaurant restaurantOf(Long idOwner) {
        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setIdOwner(idOwner);
        return restaurant;
    }

    @Test
    void getRestaurantEfficiency_shouldThrow_whenTheRestaurantBelongsToAnotherOwner() {
        when(restaurantPersistencePort.findRestaurantById(1L)).thenReturn(restaurantOf(2L));

        assertThrows(UserIsNotOwnerException.class, () -> efficiencyUseCase.getRestaurantEfficiency(1L, 3L));

        verifyNoInteractions(orderPersistencePort, traceabilityPort);
    }

    @Test
    void getRestaurantEfficiency_shouldThrow_whenTheRestaurantDoesNotExist() {
        when(restaurantPersistencePort.findRestaurantById(1L)).thenThrow(new RestaurantNotFoundException());

        assertThrows(RestaurantNotFoundException.class, () -> efficiencyUseCase.getRestaurantEfficiency(1L, 3L));

        verifyNoInteractions(orderPersistencePort, traceabilityPort);
    }

    @Test
    void getRestaurantEfficiency_shouldReturnEmptyLists_whenThereAreNoDeliveredOrders() {
        when(restaurantPersistencePort.findRestaurantById(1L)).thenReturn(restaurantOf(3L));
        when(orderPersistencePort.findDeliveredOrderIdsByRestaurant(1L)).thenReturn(List.of());

        RestaurantEfficiency result = efficiencyUseCase.getRestaurantEfficiency(1L, 3L);

        assertEquals(List.of(), result.getOrders());
        assertEquals(List.of(), result.getRanking());
        verifyNoInteractions(traceabilityPort);
    }

    @Test
    void getRestaurantEfficiency_shouldRankTheEmployeesByAverageTimeFromLowestToHighest() {
        when(restaurantPersistencePort.findRestaurantById(1L)).thenReturn(restaurantOf(3L));
        when(orderPersistencePort.findDeliveredOrderIdsByRestaurant(1L)).thenReturn(List.of(20L, 21L, 22L));
        List<OrderTime> times = List.of(
                new OrderTime(20L, 1200L, 8L, "luis@mail.com"),
                new OrderTime(21L, 600L, 7L, "ana@mail.com"),
                new OrderTime(22L, 800L, 8L, "luis@mail.com"));
        when(traceabilityPort.findOrderTimes(List.of(20L, 21L, 22L))).thenReturn(times);

        RestaurantEfficiency result = efficiencyUseCase.getRestaurantEfficiency(1L, 3L);

        assertEquals(times, result.getOrders());
        assertEquals(2, result.getRanking().size());
        assertEquals(7L, result.getRanking().get(0).getIdEmployee());
        assertEquals("ana@mail.com", result.getRanking().get(0).getEmployeeEmail());
        assertEquals(600L, result.getRanking().get(0).getAverageSeconds());
        assertEquals(1, result.getRanking().get(0).getOrders());
        assertEquals(8L, result.getRanking().get(1).getIdEmployee());
        assertEquals(1000L, result.getRanking().get(1).getAverageSeconds());
        assertEquals(2, result.getRanking().get(1).getOrders());
    }

    @Test
    void getRestaurantEfficiency_shouldKeepTheOrdersWithoutEmployeeOutOfTheRanking() {
        when(restaurantPersistencePort.findRestaurantById(1L)).thenReturn(restaurantOf(3L));
        when(orderPersistencePort.findDeliveredOrderIdsByRestaurant(1L)).thenReturn(List.of(20L));
        List<OrderTime> times = List.of(new OrderTime(20L, 900L, null, null));
        when(traceabilityPort.findOrderTimes(List.of(20L))).thenReturn(times);

        RestaurantEfficiency result = efficiencyUseCase.getRestaurantEfficiency(1L, 3L);

        assertEquals(times, result.getOrders());
        assertEquals(List.of(), result.getRanking());
    }

    @Test
    void getRestaurantEfficiency_shouldPropagateTheFailure_whenTraceabilityIsUnavailable() {
        when(restaurantPersistencePort.findRestaurantById(1L)).thenReturn(restaurantOf(3L));
        when(orderPersistencePort.findDeliveredOrderIdsByRestaurant(1L)).thenReturn(List.of(20L));
        when(traceabilityPort.findOrderTimes(List.of(20L))).thenThrow(new TraceabilityServiceUnavailableException());

        assertThrows(TraceabilityServiceUnavailableException.class,
                () -> efficiencyUseCase.getRestaurantEfficiency(1L, 3L));
    }
}
