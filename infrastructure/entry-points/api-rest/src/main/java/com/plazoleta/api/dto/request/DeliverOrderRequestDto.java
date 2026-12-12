package com.plazoleta.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeliverOrderRequestDto {

    @NotBlank(message = "pin is required")
    @Pattern(regexp = "\\d{6}", message = "pin must have 6 digits")
    private String pin;
}
