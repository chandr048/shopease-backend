package com.shopease.backend.service;

import com.shopease.backend.dto.response.OrderResponse;
import com.shopease.backend.entity.*;
import com.shopease.backend.repository.CartRepository;
import com.shopease.backend.repository.OrderRepository;
import com.shopease.backend.repository.ProductRepository;
import com.shopease.backend.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private CartRepository cartRepository;
    @Mock private ProductRepository productRepository;
    @Mock private UserRepository userRepository;
    @Mock private EntityManager entityManager;

    @InjectMocks private OrderService orderService;

    private User user;
    private Product product;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).name("Asha").email("asha@mail.com").role(Role.CUSTOMER).build();
        product = Product.builder().id(10L).name("Phone")
                .price(new BigDecimal("1000.00")).stockQuantity(5).active(true).build();
    }

    private Cart cartWith(int quantity) {
        Cart cart = Cart.builder().id(1L).user(user).build();
        cart.getItems().add(CartItem.builder().id(1L).cart(cart).product(product).quantity(quantity).build());
        return cart;
    }

    @Test
    void checkout_reducesStock_createsPendingOrder_andClearsCart() {
        Cart cart = cartWith(2);
        when(userRepository.findByEmail("asha@mail.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(productRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(product));
        when(orderRepository.saveAndFlush(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponse response = orderService.checkout("asha@mail.com");

        assertEquals(OrderStatus.PENDING, response.status());
        assertEquals(0, new BigDecimal("2000.00").compareTo(response.totalAmount()));
        assertEquals(3, product.getStockQuantity());
        assertTrue(cart.getItems().isEmpty());
    }

    @Test
    void checkout_withEmptyCart_throws() {
        Cart emptyCart = Cart.builder().id(1L).user(user).build();
        when(userRepository.findByEmail("asha@mail.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(emptyCart));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> orderService.checkout("asha@mail.com"));
        assertEquals("Cart is empty", ex.getMessage());
    }

    @Test
    void checkout_withInsufficientStock_throws_andKeepsStock() {
        Cart cart = cartWith(10);
        when(userRepository.findByEmail("asha@mail.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(productRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(product));

        assertThrows(IllegalArgumentException.class, () -> orderService.checkout("asha@mail.com"));
        assertEquals(5, product.getStockQuantity());
    }

    @Test
    void cancel_pendingOrder_restoresStock() {
        Order order = Order.builder().id(7L).user(user).status(OrderStatus.PENDING)
                .totalAmount(new BigDecimal("2000.00")).build();
        order.getItems().add(OrderItem.builder().order(order).product(product)
                .quantity(2).priceAtPurchase(new BigDecimal("1000.00")).build());

        when(orderRepository.findById(7L)).thenReturn(Optional.of(order));
        when(productRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(product));

        OrderResponse response = orderService.cancel("asha@mail.com", 7L);

        assertEquals(OrderStatus.CANCELLED, response.status());
        assertEquals(7, product.getStockQuantity());
    }

    @Test
    void cancel_paidOrder_throws() {
        Order order = Order.builder().id(7L).user(user).status(OrderStatus.PAID)
                .totalAmount(new BigDecimal("2000.00")).build();
        when(orderRepository.findById(7L)).thenReturn(Optional.of(order));

        assertThrows(IllegalArgumentException.class, () -> orderService.cancel("asha@mail.com", 7L));
    }
}