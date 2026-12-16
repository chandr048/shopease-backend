package com.shopease.backend.repository;

import com.shopease.backend.entity.Cart;
import com.shopease.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {
    Optional<Cart> findByUser(User user);
}
