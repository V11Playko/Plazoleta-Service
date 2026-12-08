package com.plazoleta.jpa.repository;

import com.plazoleta.jpa.entity.DishEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IDishRepository extends JpaRepository<DishEntity, Long> {

    Page<DishEntity> findByRestaurantIdAndActive(Long idRestaurant, boolean active, Pageable pageable);

    Page<DishEntity> findByRestaurantIdAndCategoryIdAndActive(Long idRestaurant, Long idCategory, boolean active, Pageable pageable);
}
