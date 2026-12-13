package com.plazoleta.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class EfficiencyResponseDto {

    private List<OrderTimeResponseDto> orders;
    private List<EmployeeRankingResponseDto> ranking;
}
