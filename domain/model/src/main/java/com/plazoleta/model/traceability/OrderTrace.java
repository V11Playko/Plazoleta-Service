package com.plazoleta.model.traceability;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OrderTrace {

    private Long idOrder;
    private Long idClient;
    private String clientEmail;
    private String previousState;
    private String newState;
    private Long idEmployee;
    private String employeeEmail;
}
