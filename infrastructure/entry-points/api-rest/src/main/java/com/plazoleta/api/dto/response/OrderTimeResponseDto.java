package com.plazoleta.api.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderTimeResponseDto {

    private Long idOrder;
    private Long durationSeconds;
    private Long idEmployee;
    private String employeeEmail;
}
