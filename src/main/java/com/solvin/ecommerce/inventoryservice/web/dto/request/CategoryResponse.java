package com.solvin.ecommerce.inventoryservice.web.dto.request;

import java.util.UUID;

import com.solvin.ecommerce.inventoryservice.domain.entity.Category;

public record CategoryResponse(
    UUID id,
    String name,
    String slug,
    String description,
    boolean isActive,
    String createdAt,
    String updatedAt)  
    {

        public static CategoryResponse fromEntity(Category category) {
            return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                category.getActive(),
                category.getCreatedAt().toString(),
                category.getUpdatedAt().toString()
            );
        }

    }
