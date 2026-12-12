package com.shopease.backend.dto.response;

public record CreatePaymentResponse(
        Long orderId,
        String razorpayOrderId,
        Long amount,
        String currency,
        String keyId
) {}
