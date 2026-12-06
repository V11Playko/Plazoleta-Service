package com.plazoleta.api.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DishResponseDto {
    private Long id;
    private String name;
    private String category;
    private String description;
    private Long price;
    private Long idRestaurant;
    private String urlImage;
    private boolean active;
}
