package com.example.market_hub.cart.dto.cartItem;

import jakarta.validation.constraints.Min;

public record UpdateCartItemRequest(
        @Min(1) Long quantity
) {
}
