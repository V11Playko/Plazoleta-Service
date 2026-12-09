package com.plazoleta.jpa.repository;

import com.plazoleta.jpa.entity.RestaurantEmployeeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IRestaurantEmployeeRepository extends JpaRepository<RestaurantEmployeeEntity, Long> {

    Optional<RestaurantEmployeeEntity> findByIdEmployee(Long idEmployee);

    boolean existsByIdEmployee(Long idEmployee);
}
