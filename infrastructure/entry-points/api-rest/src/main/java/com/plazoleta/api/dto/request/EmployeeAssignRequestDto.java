package com.plazoleta.api.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeAssignRequestDto {

    @NotNull
    private Long idEmployee;
}
