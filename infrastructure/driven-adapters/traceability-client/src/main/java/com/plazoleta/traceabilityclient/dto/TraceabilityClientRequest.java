package com.plazoleta.traceabilityclient.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TraceabilityClientRequest {
    private Long idOrder;
    private Long idClient;
    private String clientEmail;
    private String previousState;
    private String newState;
    private Long idEmployee;
    private String employeeEmail;
}
