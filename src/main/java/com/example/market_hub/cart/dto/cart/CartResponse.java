package com.example.market_hub.cart.dto.cart;

import com.example.market_hub.cart.dto.cartItem.CartItemResponse;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Builder
public record CartResponse(
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<CartItemResponse> cartItems
) {
}
