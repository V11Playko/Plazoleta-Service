package com.plazoleta.usecase.efficiency;

import com.plazoleta.model.efficiency.EmployeeRanking;
import com.plazoleta.model.efficiency.RestaurantEfficiency;
import com.plazoleta.model.exception.UserIsNotOwnerException;
import com.plazoleta.model.order.gateway.IOrderPersistencePort;
import com.plazoleta.model.restaurant.Restaurant;
import com.plazoleta.model.restaurant.gateways.IRestaurantPersistencePort;
import com.plazoleta.model.traceability.OrderTime;
import com.plazoleta.model.traceability.gateways.ITraceabilityPort;
import com.plazoleta.usecase.api.IEfficiencyServicePort;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class EfficiencyUseCase implements IEfficiencyServicePort {

    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final IOrderPersistencePort orderPersistencePort;
    private final ITraceabilityPort traceabilityPort;

    public EfficiencyUseCase(IRestaurantPersistencePort restaurantPersistencePort,
                             IOrderPersistencePort orderPersistencePort,
                             ITraceabilityPort traceabilityPort) {
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.orderPersistencePort = orderPersistencePort;
        this.traceabilityPort = traceabilityPort;
    }

    @Override
    public RestaurantEfficiency getRestaurantEfficiency(Long idRestaurant, Long idOwner) {
        validateOwner(idRestaurant, idOwner);

        // solo pedidos entregados; los cancelados o en proceso no se incluyen
        List<Long> deliveredOrderIds = orderPersistencePort.findDeliveredOrderIdsByRestaurant(idRestaurant);
        if (deliveredOrderIds.isEmpty()) {
            return new RestaurantEfficiency(List.of(), List.of());
        }

        List<OrderTime> orderTimes = traceabilityPort.findOrderTimes(deliveredOrderIds);
        return new RestaurantEfficiency(orderTimes, buildRanking(orderTimes));
    }

    private void validateOwner(Long idRestaurant, Long idOwner) {
        Restaurant restaurant = restaurantPersistencePort.findRestaurantById(idRestaurant);
        if (!restaurant.getIdOwner().equals(idOwner)) {
            throw new UserIsNotOwnerException();
        }
    }

    private List<EmployeeRanking> buildRanking(List<OrderTime> orderTimes) {
        return orderTimes.stream()
                .filter(orderTime -> orderTime.getIdEmployee() != null)
                .collect(Collectors.groupingBy(OrderTime::getIdEmployee))
                .values().stream()
                .map(this::toRanking)
                .sorted(Comparator.comparing(EmployeeRanking::getAverageSeconds)
                        .thenComparing(EmployeeRanking::getIdEmployee))
                .toList();
    }

    private EmployeeRanking toRanking(List<OrderTime> employeeOrders) {
        OrderTime first = employeeOrders.get(0);
        long averageSeconds = Math.round(employeeOrders.stream()
                .mapToLong(OrderTime::getDurationSeconds)
                .average()
                .orElse(0));
        return new EmployeeRanking(first.getIdEmployee(), first.getEmployeeEmail(), averageSeconds, employeeOrders.size());
    }
}
