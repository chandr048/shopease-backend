package com.shopease.backend.controller;

import com.shopease.backend.dto.request.AddToCartRequest;
import com.shopease.backend.dto.request.UpdateCartItemRequest;
import com.shopease.backend.dto.response.CartResponse;
import com.shopease.backend.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public CartResponse getCart(Authentication auth) {
        return cartService.getCart(auth.getName());
    }

    @PostMapping("/items")
    public CartResponse addItem(Authentication auth, @Valid @RequestBody AddToCartRequest request) {
        return cartService.addItem(auth.getName(), request);
    }

    @PutMapping("/items/{itemId}")
    public CartResponse updateItem(Authentication auth, @PathVariable Long itemId,
                                   @Valid @RequestBody UpdateCartItemRequest request) {
        return cartService.updateItem(auth.getName(), itemId, request);
    }

    @DeleteMapping("/items/{itemId}")
    public CartResponse removeItem(Authentication auth, @PathVariable Long itemId) {
        return cartService.removeItem(auth.getName(), itemId);
    }

    @DeleteMapping
    public CartResponse clear(Authentication auth) {
        return cartService.clear(auth.getName());
    }
}
