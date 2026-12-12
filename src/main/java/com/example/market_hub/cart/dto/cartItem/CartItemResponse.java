package com.example.market_hub.cart.dto.cartItem;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record CartItemResponse(
        Long id,
        String name,
        BigDecimal price,
        Long quantity,
        String color,
        String size,
        Long productVariantId,
        Long productId
) {
}
