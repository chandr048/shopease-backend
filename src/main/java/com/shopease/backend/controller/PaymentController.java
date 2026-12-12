package com.shopease.backend.controller;

import com.shopease.backend.dto.request.VerifyPaymentRequest;
import com.shopease.backend.dto.response.CreatePaymentResponse;
import com.shopease.backend.dto.response.PaymentResultResponse;
import com.shopease.backend.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/orders/{orderId}")
    public CreatePaymentResponse create(Authentication auth, @PathVariable Long orderId) {
        return paymentService.createPayment(auth.getName(), orderId);
    }

    @PostMapping("/verify")
    public PaymentResultResponse verify(Authentication auth,
                                        @Valid @RequestBody VerifyPaymentRequest request) {
        return paymentService.verifyPayment(auth.getName(), request);
    }
}
