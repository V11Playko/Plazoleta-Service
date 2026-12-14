package com.plazoleta.usecase.restaurant;

import com.plazoleta.model.exception.EmployeeAlreadyAssignedException;
import com.plazoleta.model.exception.EmployeeNotFoundException;
import com.plazoleta.model.exception.OwnerNotFoundException;
import com.plazoleta.model.exception.UserIsNotEmployeeException;
import com.plazoleta.model.exception.UserIsNotOwnerException;
import com.plazoleta.model.restaurant.Restaurant;
import com.plazoleta.model.restaurant.gateways.IRestaurantEmployeePersistencePort;
import com.plazoleta.model.restaurant.gateways.IRestaurantPersistencePort;
import com.plazoleta.model.user.RolesEnum;
import com.plazoleta.model.user.User;
import com.plazoleta.model.user.gateways.IUserClientPort;
import com.plazoleta.usecase.api.IRestaurantServicePort;

import java.util.List;

public class RestaurantUseCase implements IRestaurantServicePort {

    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final IUserClientPort userClientPort;
    private final IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort;


    public RestaurantUseCase(IRestaurantPersistencePort restaurantPersistencePort, IUserClientPort userClientPort, IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort) {
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.userClientPort = userClientPort;
        this.restaurantEmployeePersistencePort = restaurantEmployeePersistencePort;
    }


    @Override
    public void createRestaurant(Restaurant restaurant) {
        User owner = userClientPort.findUserById(restaurant.getIdOwner())
                .orElseThrow(OwnerNotFoundException::new);

        if (!RolesEnum.ROLE_OWNER.name().equals(owner.getRoleName())) {
            throw new UserIsNotOwnerException();
        }
        restaurantPersistencePort.createRestaurant(restaurant);
    }

    @Override
    public List<Restaurant> getAllRestaurants(int page, int numberOfElements) {
        return restaurantPersistencePort.getAllRestaurants(page, numberOfElements);
    }

    @Override
    public void assignEmployee(Long idRestaurant, Long idEmployee, Long idOwner) {
        Restaurant restaurant = restaurantPersistencePort.findRestaurantById(idRestaurant);
        if (!restaurant.getIdOwner().equals(idOwner)) {
            throw new UserIsNotOwnerException();
        }

        User employee = userClientPort.findUserById(idEmployee)
                .orElseThrow(EmployeeNotFoundException::new);
        if (!RolesEnum.ROLE_EMPLOYEE.name().equals(employee.getRoleName())) {
            throw new UserIsNotEmployeeException();
        }

        if (restaurantEmployeePersistencePort.isEmployeeAssigned(idEmployee)) {
            throw new EmployeeAlreadyAssignedException();
        }
        restaurantEmployeePersistencePort.assignEmployee(idRestaurant, idEmployee);
    }
}
