package com.shopease.backend.dto.response;

import com.shopease.backend.entity.OrderStatus;

public record PaymentResultResponse(Long orderId, OrderStatus status, String paymentId) {}
