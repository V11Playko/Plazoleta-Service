package com.plazoleta.api.rest;

import com.plazoleta.api.dto.request.DeliverOrderRequestDto;
import com.plazoleta.api.dto.request.OrderRequestDto;
import com.plazoleta.api.dto.response.OrderResponseDto;
import com.plazoleta.api.handler.IOrderHandler;
import com.plazoleta.model.order.OrderStateType;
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static com.plazoleta.api.config.Constants.ORDER_CREATED_MESSAGE;
import static com.plazoleta.api.config.Constants.RESPONSE_MESSAGE_KEY;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderRestController {

    private final IOrderHandler orderHandler;


    @Operation(summary = "Add a new Order")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Order created",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(example = "{\"message\": \"Order created successfully\"}"))),
            @ApiResponse(responseCode = "400", description = "Order already exists", content = @Content)
    })
    @PostMapping("")
    public ResponseEntity<Map<String,String>> createOrder(@Valid @RequestBody OrderRequestDto orderRequestDto,
                                                            Authentication authentication) {
        orderHandler.createOrder(orderRequestDto, idUserFrom(authentication));
        return ResponseEntity.status(HttpStatus.CREATED).body(
                Collections.singletonMap(RESPONSE_MESSAGE_KEY,ORDER_CREATED_MESSAGE)
        );
    }

    @Operation(summary = "List the orders of the employee's restaurant filtered by state")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Orders returned", content = @Content),
            @ApiResponse(responseCode = "403", description = "Employee does not belong to any restaurant", content = @Content)
    })
    @GetMapping("")
    public ResponseEntity<List<OrderResponseDto>> listOrdersByState(
            @RequestParam("state") OrderStateType state,
            @PositiveOrZero @RequestParam("page") int page,
            @Positive @RequestParam("elementsXPage") int elementsXPage,
            Authentication authentication) {
        return ResponseEntity.ok(orderHandler.listOrdersByState(state, page, elementsXPage, idUserFrom(authentication)));
    }

    @Operation(summary = "Assign a pending order to the employee and set it in preparation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order assigned", content = @Content),
            @ApiResponse(responseCode = "403", description = "Order belongs to another restaurant", content = @Content),
            @ApiResponse(responseCode = "404", description = "Order not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "Order is already assigned", content = @Content)
    })
    @PatchMapping("/{idOrder}/assign")
    public ResponseEntity<OrderResponseDto> assignOrder(@PathVariable("idOrder") Long idOrder,
                                                        Authentication authentication) {
        return ResponseEntity.ok(orderHandler.assignOrder(idUserFrom(authentication), idOrder));
    }

    @Operation(summary = "Mark an order in preparation as ready and notify the client by SMS")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order ready, client notified", content = @Content),
            @ApiResponse(responseCode = "403", description = "Order is not assigned to this employee", content = @Content),
            @ApiResponse(responseCode = "404", description = "Order or client not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "Order is not in preparation", content = @Content),
            @ApiResponse(responseCode = "503", description = "Messaging or user service unavailable", content = @Content)
    })
    @PatchMapping("/{idOrder}/ready")
    public ResponseEntity<OrderResponseDto> markOrderReady(@PathVariable("idOrder") Long idOrder,
                                                           Authentication authentication) {
        return ResponseEntity.ok(orderHandler.markOrderReady(idUserFrom(authentication), idOrder));
    }

    @Operation(summary = "Mark a ready order as delivered after validating the client's PIN")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order delivered", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid or incorrect PIN", content = @Content),
            @ApiResponse(responseCode = "403", description = "Order belongs to another restaurant", content = @Content),
            @ApiResponse(responseCode = "404", description = "Order not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "Order is not ready", content = @Content)
    })
    @PatchMapping("/{idOrder}/deliver")
    public ResponseEntity<OrderResponseDto> deliverOrder(@PathVariable("idOrder") Long idOrder,
                                                         @Valid @RequestBody DeliverOrderRequestDto deliverOrderRequestDto,
                                                         Authentication authentication) {
        return ResponseEntity.ok(orderHandler.deliverOrder(idUserFrom(authentication), idOrder, deliverOrderRequestDto.getPin()));
    }

    @Operation(summary = "Cancel a pending order of the authenticated client")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order cancelled", content = @Content),
            @ApiResponse(responseCode = "403", description = "Order belongs to another client", content = @Content),
            @ApiResponse(responseCode = "404", description = "Order not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "Order is no longer pending", content = @Content)
    })
    @PatchMapping("/{idOrder}/cancel")
    public ResponseEntity<OrderResponseDto> cancelOrder(@PathVariable("idOrder") Long idOrder,
                                                        Authentication authentication) {
        return ResponseEntity.ok(orderHandler.cancelOrder(idUserFrom(authentication), idOrder));
    }

    private Long idUserFrom(Authentication authentication) {
        return Long.valueOf(authentication.getName());
    }

}
