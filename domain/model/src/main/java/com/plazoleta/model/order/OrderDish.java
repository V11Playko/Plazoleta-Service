package com.plazoleta.model.order;

import com.plazoleta.model.dish.Dish;

public class OrderDish {

    private Dish dish;
    private int amount;

    public OrderDish( Dish dish, int amount) {
        this.dish = dish;
        this.amount = amount;
    }

    public OrderDish() {
    }

    public Dish getDish() {
        return dish;
    }

    public void setDish(Dish dish) {
        this.dish = dish;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }
}
