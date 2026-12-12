package com.plazoleta.model.order;

import com.plazoleta.model.restaurant.Restaurant;

import java.time.LocalDateTime;
import java.util.List;

public class Order {

    private Long id;
    private LocalDateTime date;
    private Long idClient;
    private OrderStateType state;
    private Long idChef;
    private String pin;
    private Restaurant restaurant;
    private List<OrderDish> dishes;

    public Order(Long id, LocalDateTime date, Long idClient, OrderStateType state, Long idChef, Restaurant restaurant, List<OrderDish> dishes) {
        this.id = id;
        this.date = date;
        this.idClient = idClient;
        this.state = state;
        this.idChef = idChef;
        this.restaurant = restaurant;
        this.dishes = dishes;
    }

    public Order() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public Long getIdClient() {
        return idClient;
    }

    public void setIdClient(Long idClient) {
        this.idClient = idClient;
    }

    public OrderStateType getState() {
        return state;
    }

    public void setState(OrderStateType state) {
        this.state = state;
    }

    public Long getIdChef() {
        return idChef;
    }

    public void setIdChef(Long idChef) {
        this.idChef = idChef;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public void setRestaurant(Restaurant restaurant) {
        this.restaurant = restaurant;
    }

    public List<OrderDish> getDishes() {
        return dishes;
    }

    public void setDishes(List<OrderDish> dishes) {
        this.dishes = dishes;
    }
}
