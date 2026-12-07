package com.plazoleta.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DishModifyRequestDto {

    private Long id;
    @NotBlank(message = "Field 'description' it's required for update")
    private String description;
    @NotNull(message = "Field 'price' it's required for update")
    @Positive(message = "Field 'price' must be greater than 0")
    private Long price;
}
