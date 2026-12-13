package com.plazoleta.api.rest;

import com.plazoleta.api.dto.response.EfficiencyResponseDto;
import com.plazoleta.api.handler.IEfficiencyHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
public class EfficiencyRestController {

    private final IEfficiencyHandler efficiencyHandler;

    @Operation(summary = "Efficiency of the delivered orders of the owner's restaurant and ranking of employees")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Time of each delivered order and employee ranking",
                    content = @Content),
            @ApiResponse(responseCode = "403", description = "Restaurant belongs to another owner", content = @Content),
            @ApiResponse(responseCode = "404", description = "Restaurant not found", content = @Content),
            @ApiResponse(responseCode = "503", description = "Traceability service unavailable", content = @Content)
    })
    @GetMapping("/{idRestaurant}/efficiency")
    public ResponseEntity<EfficiencyResponseDto> getRestaurantEfficiency(@PathVariable("idRestaurant") Long idRestaurant,
                                                                         Authentication authentication) {
        return ResponseEntity.ok(efficiencyHandler.getRestaurantEfficiency(idRestaurant,
                Long.valueOf(authentication.getName())));
    }
}
