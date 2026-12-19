package com.shopease.backend.service;

import com.shopease.backend.dto.response.OrderItemResponse;
import com.shopease.backend.dto.response.OrderResponse;
import com.shopease.backend.dto.response.PageResponse;
import com.shopease.backend.entity.*;
import com.shopease.backend.exception.ResourceNotFoundException;
import com.shopease.backend.repository.CartRepository;
import com.shopease.backend.repository.OrderRepository;
import com.shopease.backend.repository.ProductRepository;
import com.shopease.backend.repository.UserRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final EntityManager entityManager;

    @Transactional
    public OrderResponse checkout(String email) {
        User user = findUser(email);
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException("Cart is empty"));
        if (cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }

        Order order = Order.builder()
                .user(user)
                .status(OrderStatus.PENDING)
                .totalAmount(BigDecimal.ZERO)
                .build();

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem cartItem : cart.getItems()) {
            Product product = lockProduct(cartItem.getProduct());

            if (!product.isActive()) {
                throw new IllegalArgumentException(product.getName() + " is no longer available");
            }
            if (product.getStockQuantity() < cartItem.getQuantity()) {
                throw new IllegalArgumentException("Insufficient stock for " + product.getName());
            }

            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());

            order.getItems().add(OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(cartItem.getQuantity())
                    .priceAtPurchase(product.getPrice())
                    .build());

            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        }

        order.setTotalAmount(total);
        Order saved = orderRepository.saveAndFlush(order);

        cart.getItems().clear();
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(String email) {
        return orderRepository.findByUserOrderByCreatedAtDesc(findUser(email)).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getMyOrder(String email, Long orderId) {
        return toResponse(findOwnedOrder(email, orderId));
    }

    @Transactional
    public OrderResponse cancel(String email, Long orderId) {
        Order order = findOwnedOrder(email, orderId);
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalArgumentException("Only PENDING orders can be cancelled");
        }

        for (OrderItem item : order.getItems()) {
            Product product = lockProduct(item.getProduct());
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
        }
        order.setStatus(OrderStatus.CANCELLED);
        return toResponse(order);
    }

    // ---------- admin ----------

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getAllOrders(Pageable pageable) {
        return PageResponse.from(orderRepository.findAll(pageable).map(this::toResponse));
    }

    @Transactional
    public OrderResponse updateStatus(Long orderId, OrderStatus status) {
        if (status != OrderStatus.SHIPPED && status != OrderStatus.DELIVERED) {
            throw new IllegalArgumentException("Admin can only set SHIPPED or DELIVERED");
        }
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id " + orderId));
        order.setStatus(status);
        return toResponse(order);
    }

    // ---------- helpers ----------

    // Locks the product row (SELECT ... FOR UPDATE) and returns a fresh copy.
    // The copy loaded earlier in this transaction is detached first so Hibernate
    // does not return stale stock for the locked row.
    private Product lockProduct(Product loaded) {
        entityManager.detach(loaded);
        return productRepository.findByIdForUpdate(loaded.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Product no longer exists"));
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Order findOwnedOrder(String email, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id " + orderId));
        if (!order.getUser().getEmail().equals(email)) {
            // same message as "not found" so we don't reveal other users' order ids
            throw new ResourceNotFoundException("Order not found with id " + orderId);
        }
        return order;
    }

    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(i -> new OrderItemResponse(
                        i.getProduct().getId(),
                        i.getProduct().getName(),
                        i.getQuantity(),
                        i.getPriceAtPurchase(),
                        i.getPriceAtPurchase().multiply(BigDecimal.valueOf(i.getQuantity()))))
                .toList();
        return new OrderResponse(order.getId(), items, order.getTotalAmount(),
                order.getStatus(), order.getCreatedAt());
    }
}