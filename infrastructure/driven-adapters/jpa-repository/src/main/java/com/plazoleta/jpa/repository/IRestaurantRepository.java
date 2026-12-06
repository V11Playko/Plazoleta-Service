package com.plazoleta.jpa.repository;

import com.plazoleta.jpa.entity.RestaurantEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IRestaurantRepository extends JpaRepository<RestaurantEntity, Long> {
    RestaurantEntity findById(long id);
}
