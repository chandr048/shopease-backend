package com.shopease.backend.service;

import com.shopease.backend.dto.request.CategoryRequest;
import com.shopease.backend.dto.response.CategoryResponse;
import com.shopease.backend.entity.Category;
import com.shopease.backend.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryResponse create(CategoryRequest request) {
        Category saved = categoryRepository.save(Category.builder().name(request.name()).build());
        return new CategoryResponse(saved.getId(), saved.getName());
    }

    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll().stream()
                .map(c -> new CategoryResponse(c.getId(), c.getName()))
                .toList();
    }
}
