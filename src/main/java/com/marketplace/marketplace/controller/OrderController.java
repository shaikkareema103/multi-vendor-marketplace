package com.marketplace.marketplace.controller;

import com.marketplace.marketplace.dto.OrderResponse;
import com.marketplace.marketplace.dto.PlaceOrderRequest;
import com.marketplace.marketplace.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/orders")
    public ResponseEntity<OrderResponse> placeOrder(
            @Valid @RequestBody PlaceOrderRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(
                orderService.placeOrder(request, authentication.getName()));
    }

    @GetMapping("/orders")
    public ResponseEntity<List<OrderResponse>> getMyOrders(
            Authentication authentication) {
        return ResponseEntity.ok(
                orderService.getBuyerOrders(authentication.getName()));
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<OrderResponse> getOrder(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(
                orderService.getOrderById(id, authentication.getName()));
    }

    @PutMapping("/vendor/orders/{id}/status")
    public ResponseEntity<OrderResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam String status,
            Authentication authentication) {
        return ResponseEntity.ok(
                orderService.updateOrderStatus(
                        id, status, authentication.getName()));
    }

    @GetMapping("/admin/orders")
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }
}