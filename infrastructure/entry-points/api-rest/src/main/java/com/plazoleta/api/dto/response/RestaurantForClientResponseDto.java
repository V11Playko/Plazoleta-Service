package com.plazoleta.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class RestaurantForClientResponseDto {
    private String name;
    private String urlLogo;
}

