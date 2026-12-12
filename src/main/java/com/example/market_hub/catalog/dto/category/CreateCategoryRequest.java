package com.example.market_hub.catalog.dto.category;

import jakarta.validation.constraints.NotBlank;

public record CreateCategoryRequest(
        @NotBlank String name,
        Long parentCategoryId
) {
}
