package com.solvin.ecommerce.inventoryservice.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.solvin.ecommerce.inventoryservice.domain.entity.Category;
import com.solvin.ecommerce.inventoryservice.exception.ConflictException;
import com.solvin.ecommerce.inventoryservice.exception.ResourceNotFoundException;
import com.solvin.ecommerce.inventoryservice.repository.CategoryRepository;
import com.solvin.ecommerce.inventoryservice.web.dto.request.CategoryResponse;
import com.solvin.ecommerce.inventoryservice.web.dto.request.CreateCategoryRequest;
import com.solvin.ecommerce.inventoryservice.web.dto.request.UpdateCategoryRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional
    public CategoryResponse createCategory(CreateCategoryRequest request) {

        //Check if slug already exists
        if (categoryRepository.existsBySlug(request.slug())) {
            throw new ConflictException(request.slug() + "Category slug already exists");
        }

        Category category = new Category(request.name(), request.slug(), request.description(), true);
        Category savedCategory = categoryRepository.save(category);
        log.info("Category: {} created successfully with ID: {}", savedCategory.getName(), savedCategory.getId());

        return CategoryResponse.fromEntity(savedCategory);
    }

    public CategoryResponse getCategoryBySlug(String slug) {
        Category category = categoryRepository.findBySlugAndActiveTrue(slug)
                .orElseThrow(() -> new RuntimeException("Category with slug " + slug + " not found"));
        return CategoryResponse.fromEntity(category);
    }

    public CategoryResponse getCategoryByName(String name) {
        Category category = categoryRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Category with name " + name + " not found"));
        return CategoryResponse.fromEntity(category);
    }

    public CategoryResponse getCategoryById(UUID id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category with ID " + id + " not found"));
        return CategoryResponse.fromEntity(category);
    }

    public List<CategoryResponse> getAllCategories() {
        List<Category> categories = categoryRepository.findAllByActiveTrueOrderByNameAsc();
        return categories.stream()
                .map(CategoryResponse::fromEntity)
                .toList();
    }

    public List<CategoryResponse> searchCategoriesByName(String term) {
        List<Category> categories = categoryRepository.searchByName(term);
        return categories.stream()
                .map(CategoryResponse::fromEntity)
                .toList();
    }

    @Transactional
    public CategoryResponse updateCategory(UUID id, UpdateCategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));

        // Check if slug is being updated and if it already exists
        if (!category.getSlug().equals(request.slug()) && categoryRepository.existsBySlugAndIdNot(request.slug(), category.getId())) {
            throw new ConflictException("Category slug '" + request.slug() + "' already exists");
        }

        //apply only non-null fields from request to category
        if (request.name() != null) {
            category.setName(request.name());
        }
        if (request.slug() != null) {
            category.setSlug(request.slug());
        }
        if (request.description() != null) {
            category.setDescription(request.description());
        }

        Category updatedCategory = categoryRepository.save(category);
        log.info("Category: {} updated successfully with ID: {}", updatedCategory.getName(), updatedCategory.getId());

        return CategoryResponse.fromEntity(updatedCategory);
    }

    @Transactional
    public void deleteCategory(UUID id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));

        category.setActive(false);
        categoryRepository.save(category);
        log.info("Category with ID: {} soft deleted successfully", id);
    }

}
