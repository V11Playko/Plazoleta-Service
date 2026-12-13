package com.plazoleta.traceabilityclient.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OrderTimeClientResponse {
    private Long idOrder;
    private Long durationSeconds;
    private Long idEmployee;
    private String employeeEmail;
}
