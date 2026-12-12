package com.example.market_hub.catalog.dto.productVariant;

import jakarta.validation.constraints.NotBlank;

public record UpdateProductVariantRequest(

        @NotBlank
        String color,

        @NotBlank
        String size,

        Long productId
) {
}
