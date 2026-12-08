package com.plazoleta.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DishRequestDto {

    @NotBlank(message = "Field 'name' is required")
    private String name;

    @NotBlank(message = "Field 'category' is required")
    private String category;

    @NotBlank(message = "Field 'description' is required")
    private String description;

    @NotNull(message = "Field 'price' is required")
    @Positive(message = "Field 'price' must be a positive integer greater than 0")
    private Long price;

    @NotNull(message = "Field 'idRestaurant' is required")
    private Long idRestaurant;

    @NotBlank(message = "Field 'urlImage' is required")
    private String urlImage;

    @NotNull(message = "Field 'idCategory' is required")
    private Long idCategory;
}
