package com.plazoleta.jpa.repository;

import com.plazoleta.jpa.entity.OrderEntity;
import com.plazoleta.model.order.OrderStateType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IOrderRepository extends CrudRepository<OrderEntity, Long> {

    boolean existsByIdClientAndStateIn(Long idClient, List<OrderStateType> states);

    Page<OrderEntity> findByRestaurantIdAndState(Long idRestaurant, OrderStateType state, Pageable pageable);

    @Query("select o.id from OrderEntity o where o.restaurant.id = :idRestaurant and o.state = :state")
    List<Long> findIdsByRestaurantIdAndState(@Param("idRestaurant") Long idRestaurant,
                                             @Param("state") OrderStateType state);
}
