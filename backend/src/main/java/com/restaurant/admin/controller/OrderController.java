package com.restaurant.admin.controller;

import com.restaurant.admin.dto.CreateOrderRequest;
import com.restaurant.admin.dto.DashboardStatsDto;
import com.restaurant.admin.dto.FoodItemDto;
import com.restaurant.admin.dto.OrderDetailDto;
import com.restaurant.admin.dto.OrderSummaryDto;
import com.restaurant.admin.dto.UpdateOrderStatusRequest;
import com.restaurant.admin.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST API endpoints for restaurant order administration and dashboard metrics.
 */
@RestController
@RequestMapping("/api")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/orders")
    public ResponseEntity<List<OrderSummaryDto>> getAllOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search
    ) {
        return ResponseEntity.ok(orderService.getOrders(status, search));
    }

    @GetMapping("/orders/status/{status}")
    public ResponseEntity<List<OrderSummaryDto>> getOrdersByStatus(@PathVariable String status) {
        return ResponseEntity.ok(orderService.getOrdersByStatus(status));
    }

    @GetMapping("/orders/stats")
    public ResponseEntity<DashboardStatsDto> getDashboardStats() {
        return ResponseEntity.ok(orderService.getDashboardStats());
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<OrderDetailDto> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @PostMapping("/orders")
    public ResponseEntity<OrderDetailDto> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(request));
    }

    @PatchMapping("/orders/{id}/status")
    public ResponseEntity<OrderDetailDto> patchOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateOrderStatusRequest request
    ) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, request.status()));
    }

    @PutMapping("/orders/{id}/status")
    public ResponseEntity<OrderDetailDto> putOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateOrderStatusRequest request
    ) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, request.status()));
    }

    @GetMapping("/menu-items")
    public ResponseEntity<List<FoodItemDto>> getMenuItems() {
        return ResponseEntity.ok(orderService.getAvailableMenuItems());
    }
}
