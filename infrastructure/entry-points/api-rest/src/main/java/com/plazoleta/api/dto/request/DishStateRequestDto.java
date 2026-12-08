package com.plazoleta.api.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DishStateRequestDto {

    private Long id;

    @NotNull(message = "new state is required")
    private Boolean active;
}
