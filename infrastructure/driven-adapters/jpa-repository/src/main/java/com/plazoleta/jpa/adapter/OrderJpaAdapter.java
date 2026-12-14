package com.plazoleta.jpa.adapter;

import com.plazoleta.jpa.entity.OrderEntity;
import com.plazoleta.jpa.mapper.IOrderEntityMapper;
import com.plazoleta.jpa.repository.IOrderRepository;
import com.plazoleta.model.dish.Dish;
import com.plazoleta.model.exception.OrderNotFoundException;
import com.plazoleta.model.order.Order;
import com.plazoleta.model.order.OrderStateType;
import com.plazoleta.model.order.gateway.IOrderPersistencePort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;

@RequiredArgsConstructor
public class OrderJpaAdapter implements IOrderPersistencePort {

    private final IOrderRepository orderRepository;
    private final IOrderEntityMapper orderEntityMapper;


    @Override
    public void createOrder(Order order) {
        OrderEntity saved = orderRepository.save(orderEntityMapper.toEntity(order));
        order.setId(saved.getId());
    }

    @Override
    public boolean hasActiveOrder(Long idClient) {
        return orderRepository.existsByIdClientAndStateIn(idClient,
                List.of(OrderStateType.PENDIENTE, OrderStateType.EN_PREPARACION, OrderStateType.LISTO));
    }

    @Override
    public List<Order> listOrdersByRestaurantAndState(Long idRestaurant, OrderStateType orderState, int page, int pageSize) {
        PageRequest olderFirst = PageRequest.of(page, pageSize, Sort.by("date").ascending());
        return orderRepository.findByRestaurantIdAndState(idRestaurant, orderState, olderFirst)
                .getContent().stream()
                .map(orderEntityMapper::toModel)
                .toList();
    }

    @Override
    public Order findOrderById(Long idOrder) {
        return orderEntityMapper.toModel(orderRepository.findById(idOrder)
                .orElseThrow(OrderNotFoundException::new));
    }

    @Override
    public void updateOrder(Order order) {
        orderRepository.save(orderEntityMapper.toEntity(order));
    }

    @Override
    public List<Long> findDeliveredOrderIdsByRestaurant(Long idRestaurant) {
        return orderRepository.findIdsByRestaurantIdAndState(idRestaurant, OrderStateType.ENTREGADO);
    }
}
