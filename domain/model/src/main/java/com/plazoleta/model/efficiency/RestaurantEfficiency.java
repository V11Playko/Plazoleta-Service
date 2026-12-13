package com.plazoleta.model.efficiency;

import com.plazoleta.model.traceability.OrderTime;

import java.util.List;

public class RestaurantEfficiency {

    private List<OrderTime> orders;
    private List<EmployeeRanking> ranking;

    public RestaurantEfficiency() {
    }

    public RestaurantEfficiency(List<OrderTime> orders, List<EmployeeRanking> ranking) {
        this.orders = orders;
        this.ranking = ranking;
    }

    public List<OrderTime> getOrders() {
        return orders;
    }

    public void setOrders(List<OrderTime> orders) {
        this.orders = orders;
    }

    public List<EmployeeRanking> getRanking() {
        return ranking;
    }

    public void setRanking(List<EmployeeRanking> ranking) {
        this.ranking = ranking;
    }
}
