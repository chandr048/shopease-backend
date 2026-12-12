package com.shopease.backend.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AddToCartRequest(
        @NotNull Long productId,
        @NotNull @Min(value = 1, message = "Quantity must be at least 1") Integer quantity
) {}
