package com.plazoleta.jpa.entity;

import jakarta.persistence.Embeddable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class OrderDishEmbeddable {

    @ManyToOne
    @JoinColumn(name = "id_dish")
    private DishEntity dish;

    private int amount;
}
