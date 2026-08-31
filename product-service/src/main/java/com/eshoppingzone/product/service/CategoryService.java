package com.eshoppingzone.product.service;

import com.eshoppingzone.product.dto.CategoryDto;
import com.eshoppingzone.product.dto.CreateCategoryRequest;

import java.util.List;

public interface CategoryService {
    CategoryDto createCategory(CreateCategoryRequest request);
    List<CategoryDto> getAllCategories();
    List<CategoryDto> getActiveCategories();
    CategoryDto updateCategory(Long id, CreateCategoryRequest request);
    void deleteCategory(Long id);
}
