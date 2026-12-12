package com.example.market_hub.catalog.dto.category;

import jakarta.validation.constraints.NotBlank;

public record UpdateCategoryRequest(

        @NotBlank
        String name,

        Long parentId
) {
}
