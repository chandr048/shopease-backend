package com.shopease.backend.service;

import com.shopease.backend.entity.Product;
import com.shopease.backend.exception.ResourceNotFoundException;
import com.shopease.backend.repository.CategoryRepository;
import com.shopease.backend.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock private ProductRepository productRepository;
    @Mock private CategoryRepository categoryRepository;

    @InjectMocks private ProductService productService;

    @Test
    void getById_whenMissing_throwsNotFound() {
        when(productRepository.findByIdAndActiveTrue(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.getById(99L));
    }

    @Test
    void delete_marksProductInactive_insteadOfRemovingIt() {
        Product product = Product.builder().id(1L).name("Phone")
                .price(new BigDecimal("1000.00")).stockQuantity(5).active(true).build();
        when(productRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(product));

        productService.delete(1L);

        assertFalse(product.isActive());
        verify(productRepository).save(product);
    }
}
