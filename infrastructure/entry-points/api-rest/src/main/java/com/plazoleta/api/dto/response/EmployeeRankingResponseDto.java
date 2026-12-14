package com.plazoleta.api.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeRankingResponseDto {

    private Long idEmployee;
    private String employeeEmail;
    private Long averageSeconds;
    private Integer orders;
}
