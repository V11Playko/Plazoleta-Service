package com.plazoleta.model.restaurant.gateways;

public interface IRestaurantEmployeePersistencePort {

    Long findRestaurantIdByEmployeeId(Long idEmployee);

    boolean isEmployeeAssigned(Long idEmployee);

    void assignEmployee(Long idRestaurant, Long idEmployee);
}
