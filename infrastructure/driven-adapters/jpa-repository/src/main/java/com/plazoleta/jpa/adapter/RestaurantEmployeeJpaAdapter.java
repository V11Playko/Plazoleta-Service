package com.plazoleta.jpa.adapter;

import com.plazoleta.jpa.entity.RestaurantEmployeeEntity;
import com.plazoleta.jpa.repository.IRestaurantEmployeeRepository;
import com.plazoleta.jpa.repository.IRestaurantRepository;
import com.plazoleta.model.exception.EmployeeNotAssignedToRestaurantException;
import com.plazoleta.model.restaurant.gateways.IRestaurantEmployeePersistencePort;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class RestaurantEmployeeJpaAdapter implements IRestaurantEmployeePersistencePort {

    private final IRestaurantEmployeeRepository restaurantEmployeeRepository;
    private final IRestaurantRepository restaurantRepository;

    @Override
    public Long findRestaurantIdByEmployeeId(Long idEmployee) {
        return restaurantEmployeeRepository.findByIdEmployee(idEmployee)
                .map(RestaurantEmployeeEntity::getRestaurant)
                .map(restaurant -> restaurant.getId())
                .orElseThrow(EmployeeNotAssignedToRestaurantException::new);
    }

    @Override
    public boolean isEmployeeAssigned(Long idEmployee) {
        return restaurantEmployeeRepository.existsByIdEmployee(idEmployee);
    }

    @Override
    public void assignEmployee(Long idRestaurant, Long idEmployee) {
        RestaurantEmployeeEntity entity = new RestaurantEmployeeEntity();
        entity.setIdEmployee(idEmployee);
        entity.setRestaurant(restaurantRepository.getReferenceById(idRestaurant));
        restaurantEmployeeRepository.save(entity);
    }
}
