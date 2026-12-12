package com.example.market_hub.order.controller;

import com.example.market_hub.order.dto.CreateOrderResponse;
import com.example.market_hub.order.service.OrderService;
import com.example.market_hub.order.dto.OrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<CreateOrderResponse> create() {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.create());
    }

    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable Long orderId) {
        orderService.cancel(orderId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{orderId}/refund")
    public ResponseEntity<Void> refund(@PathVariable Long orderId) {
        orderService.refund(orderId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getById(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.getById(orderId));
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllByCurrentUser() {
        return ResponseEntity.ok(orderService.getAllByCurrentUser());
    }
}
