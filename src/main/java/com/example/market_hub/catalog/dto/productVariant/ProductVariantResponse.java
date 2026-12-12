package com.example.market_hub.catalog.dto.productVariant;

import lombok.Builder;

@Builder
public record ProductVariantResponse(
        Long id,
        String color,
        String size,
        Long productId
) {
}
