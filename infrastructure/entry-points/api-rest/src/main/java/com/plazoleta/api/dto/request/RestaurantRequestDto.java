package com.plazoleta.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RestaurantRequestDto {

    @NotBlank(message = "Field 'name' is required")
    @Pattern(regexp = "^(?=.*\\p{L}).+$",
            message = "Field 'name' cannot contain only numbers; it must include at least one letter")
    private String name;

    @NotBlank(message = "Field 'address' is required")
    private String address;

    @NotNull(message = "Field 'idOwner' is required")
    private Long idOwner;

    @NotBlank(message = "Field 'phone' is required")
    @Pattern(regexp = "^(?=.{1,13}$)\\+?\\d+$",
            message = "Field 'phone' must have at most 13 characters: numbers and an optional leading +")
    private String phone;

    @NotBlank(message = "Field 'urlLogo' is required")
    private String urlLogo;

    @NotBlank(message = "Field 'nit' is required")
    @Pattern(regexp = "^\\d+$", message = "Field 'nit' must contain only numbers")
    private String nit;
}
