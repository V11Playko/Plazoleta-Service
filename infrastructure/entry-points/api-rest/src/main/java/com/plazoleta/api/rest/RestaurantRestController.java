package com.plazoleta.api.rest;

import com.plazoleta.api.dto.request.EmployeeAssignRequestDto;
import com.plazoleta.api.dto.request.RestaurantRequestDto;
import com.plazoleta.api.dto.response.DishResponseDto;
import com.plazoleta.api.dto.response.RestaurantForClientResponseDto;
import com.plazoleta.api.handler.IDishHandler;
import com.plazoleta.api.handler.IRestaurantHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static com.plazoleta.api.config.Constants.EMPLOYEE_ASSIGNED_MESSAGE;
import static com.plazoleta.api.config.Constants.RESPONSE_MESSAGE_KEY;
import static com.plazoleta.api.config.Constants.RESTAURANT_CREATED_MESSAGE;


@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
public class RestaurantRestController {

    private final IRestaurantHandler restaurantHandler;
    private final IDishHandler dishHandler;

    @Operation(summary = "Add a new Restaurant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Restaurant created",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(example = "{\"message\": \"Restaurant created successfully\"}"))),
            @ApiResponse(responseCode = "409", description = "Restaurant already exists", content = @Content)
    })
    @PostMapping()
    public ResponseEntity<Map<String, String>> createRestaurant(@RequestBody @Valid RestaurantRequestDto restaurantRequestDto) {
        restaurantHandler.createRestaurant(restaurantRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Collections.singletonMap(RESPONSE_MESSAGE_KEY, RESTAURANT_CREATED_MESSAGE));
    }

    @Operation(summary = "Get all the restaurants")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Restaurants list returned", content = @Content),
            @ApiResponse(responseCode = "409", description = "Restaurant already exists", content = @Content)
    })
    @GetMapping()
    public ResponseEntity<List<RestaurantForClientResponseDto>> listRestaurant(
            @PositiveOrZero @RequestParam("page") int page,
            @Positive @RequestParam("elementsXPage") int elementsXPage
    ){
        return ResponseEntity.ok(restaurantHandler.getAllRestaurants(page, elementsXPage));
    }

    @Operation(summary = "Link an employee to a restaurant of the owner")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Employee linked",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(example = "{\"message\": \"Employee assigned successfully\"}"))),
            @ApiResponse(responseCode = "400", description = "Restaurant is not the owner's or user is not an employee", content = @Content),
            @ApiResponse(responseCode = "404", description = "Restaurant or employee not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "Employee already linked to a restaurant", content = @Content)
    })
    @PostMapping("/{idRestaurant}/employees")
    public ResponseEntity<Map<String, String>> assignEmployee(
            @PathVariable("idRestaurant") Long idRestaurant,
            @RequestBody @Valid EmployeeAssignRequestDto employeeAssignRequestDto,
            Authentication authentication) {
        restaurantHandler.assignEmployee(idRestaurant, employeeAssignRequestDto.getIdEmployee(),
                Long.valueOf(authentication.getName()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Collections.singletonMap(RESPONSE_MESSAGE_KEY, EMPLOYEE_ASSIGNED_MESSAGE));
    }

    @Operation(summary = "Get the menu of a restaurant, optionally filtered by category")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Dishes returned", content = @Content),
            @ApiResponse(responseCode = "404", description = "Restaurant not found", content = @Content)
    })
    @GetMapping("/{idRestaurant}/dishes")
    public ResponseEntity<List<DishResponseDto>> listDishes(
            @PathVariable("idRestaurant") Long idRestaurant,
            @RequestParam(name = "idCategory", required = false) Long idCategory,
            @PositiveOrZero @RequestParam("page") int page,
            @Positive @RequestParam("elementsXPage") int elementsXPage
    ) {
        return ResponseEntity.ok(dishHandler.getDishesByRestaurant(idRestaurant, idCategory, page, elementsXPage));
    }
}
