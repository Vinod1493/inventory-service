package com.solvin.ecommerce.inventoryservice.web.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateCategoryRequest(

        @Size(max = 100, message = "Category name must not exceed 100 characters")
        String name,

        @Size(max = 100, message = "Category slug must not exceed 100 characters")
        @Pattern(
            regexp = "^[a-z0-9\\-]+$",
            message = "Slug must contain only lowercase letters, numbers, and hyphens"
        )
        String slug,


        String description,

        Boolean active
) {
    
}
