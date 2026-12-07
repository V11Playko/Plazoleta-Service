package com.plazoleta.api.rest;


import com.plazoleta.api.dto.request.DishModifyRequestDto;
import com.plazoleta.api.dto.request.DishRequestDto;
import com.plazoleta.api.dto.request.DishStateRequestDto;
import com.plazoleta.api.dto.response.DishResponseDto;
import com.plazoleta.api.handler.IDishHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;

import static com.plazoleta.api.config.Constants.DISH_CREATED_MESSAGE;
import static com.plazoleta.api.config.Constants.RESPONSE_MESSAGE_KEY;

@RestController
@RequestMapping("/api/v1/dishes")
@RequiredArgsConstructor
public class DishRestController {

    private final IDishHandler dishHandler;

    @Operation(summary = "Add a new dish")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Dish created",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(example = "{\"message\": \"Dish created successfully\"}"))),
            @ApiResponse(responseCode = "409", description = "Dish already exists", content = @Content)
    })
    @PostMapping()
    public ResponseEntity<Map<String, String>> createDish(@RequestBody @Valid DishRequestDto dishRequestDto,
                                                          Authentication authentication) {
        dishHandler.createDish(dishRequestDto, idUserFrom(authentication));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Collections.singletonMap(RESPONSE_MESSAGE_KEY, DISH_CREATED_MESSAGE));
    }

    @Operation(summary = "Get dish",
            responses = {
                    @ApiResponse(responseCode = "200", description = "The dish returned",
                            content = @Content(mediaType = "application/json",
                                    array = @ArraySchema(schema = @Schema(implementation = DishResponseDto.class)))),
                    @ApiResponse(responseCode = "404", description = "No data found",
                            content = @Content(mediaType = "application/json"))})
    @GetMapping("/{id}")
    public ResponseEntity<DishResponseDto> getDish(@PathVariable Long id) {
        return ResponseEntity.ok(dishHandler.getDishById(id));
    }

    @Operation(summary = "Update dish",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Dish updated", content = @Content),
                    @ApiResponse(responseCode = "400", description = "Invalid fields or user is not the restaurant owner",
                            content = @Content),
                    @ApiResponse(responseCode = "404", description = "Dish not found", content = @Content)})
    @PatchMapping("/{id}")
    public ResponseEntity<Void> updateDish(@PathVariable("id") Long id, @RequestBody @Valid DishModifyRequestDto dishModifyRequestDto,
                                           Authentication authentication) {
        dishModifyRequestDto.setId(id);
        dishHandler.updateDish(dishModifyRequestDto, idUserFrom(authentication));
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Operation(summary = "Update dish state",
            responses = {
                    @ApiResponse(responseCode = "200", description = "The dish  state updated",
                            content = @Content(mediaType = "application/json",
                                    array = @ArraySchema(schema = @Schema(implementation = DishResponseDto.class)))),
                    @ApiResponse(responseCode = "404", description = "No data found")})
    @PatchMapping("/states/{id}")
    public ResponseEntity<DishResponseDto> updateDishState(@PathVariable("id") Long id,@Valid @RequestBody DishStateRequestDto dishStateRequestDto,
                                                           Authentication authentication) {
        dishStateRequestDto.setId(id);
        dishHandler.updateDishState(dishStateRequestDto, idUserFrom(authentication));
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    private Long idUserFrom(Authentication authentication) {
        return Long.valueOf(authentication.getName());
    }

}
