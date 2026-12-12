package com.shopease.backend.service;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.shopease.backend.dto.request.VerifyPaymentRequest;
import com.shopease.backend.dto.response.CreatePaymentResponse;
import com.shopease.backend.dto.response.PaymentResultResponse;
import com.shopease.backend.entity.Order;
import com.shopease.backend.entity.OrderStatus;
import com.shopease.backend.exception.PaymentGatewayException;
import com.shopease.backend.exception.ResourceNotFoundException;
import com.shopease.backend.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final RazorpayClient razorpayClient;
    private final OrderRepository orderRepository;

    @Value("${razorpay.key-id}")
    private String keyId;

    @Value("${razorpay.key-secret}")
    private String keySecret;

    @Transactional
    public CreatePaymentResponse createPayment(String email, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id " + orderId));
        checkOwner(order, email, "Order not found with id " + orderId);

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalArgumentException("Only PENDING orders can be paid");
        }

        // Razorpay works in paise (1 rupee = 100 paise)
        long amountInPaise = order.getTotalAmount()
                .multiply(BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();

        if (order.getRazorpayOrderId() == null) {
            try {
                JSONObject options = new JSONObject();
                options.put("amount", amountInPaise);
                options.put("currency", "INR");
                options.put("receipt", "order_" + order.getId());

                com.razorpay.Order razorpayOrder = razorpayClient.orders.create(options);
                String razorpayOrderId = razorpayOrder.get("id");
                order.setRazorpayOrderId(razorpayOrderId);
            } catch (RazorpayException e) {
                throw new PaymentGatewayException("Could not create Razorpay order", e);
            }
        }

        return new CreatePaymentResponse(order.getId(), order.getRazorpayOrderId(),
                amountInPaise, "INR", keyId);
    }

    @Transactional
    public PaymentResultResponse verifyPayment(String email, VerifyPaymentRequest request) {
        Order order = orderRepository.findByRazorpayOrderId(request.razorpayOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found for this payment"));
        checkOwner(order, email, "Order not found for this payment");

        // Safe to call twice: an already paid order just returns its result
        if (order.getStatus() == OrderStatus.PAID) {
            return new PaymentResultResponse(order.getId(), order.getStatus(), order.getRazorpayPaymentId());
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalArgumentException("Order cannot be paid in status " + order.getStatus());
        }

        String payload = request.razorpayOrderId() + "|" + request.razorpayPaymentId();
        String expected = hmacSha256Hex(payload, keySecret);

        boolean valid = MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                request.razorpaySignature().getBytes(StandardCharsets.UTF_8));

        if (!valid) {
            throw new IllegalArgumentException("Invalid payment signature");
        }

        order.setRazorpayPaymentId(request.razorpayPaymentId());
        order.setStatus(OrderStatus.PAID);
        return new PaymentResultResponse(order.getId(), order.getStatus(), order.getRazorpayPaymentId());
    }

    private void checkOwner(Order order, String email, String message) {
        if (!order.getUser().getEmail().equals(email)) {
            throw new ResourceNotFoundException(message);
        }
    }

    private String hmacSha256Hex(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Could not compute signature", e);
        }
    }
}
