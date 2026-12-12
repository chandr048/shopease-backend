package com.shopease.backend.controller;

import com.shopease.backend.dto.response.OrderResponse;
import com.shopease.backend.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> checkout(Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.checkout(auth.getName()));
    }

    @GetMapping
    public List<OrderResponse> myOrders(Authentication auth) {
        return orderService.getMyOrders(auth.getName());
    }

    @GetMapping("/{id}")
    public OrderResponse getOne(Authentication auth, @PathVariable Long id) {
        return orderService.getMyOrder(auth.getName(), id);
    }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(Authentication auth, @PathVariable Long id) {
        return orderService.cancel(auth.getName(), id);
    }
}
