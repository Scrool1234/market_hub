package com.example.market_hub.cart.dto.cart;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record MergeGuestCartRequest(
        @NotNull List<MergeGuestCartItemDTO> mergeGuestCartItems
) {

    public record MergeGuestCartItemDTO(
            @NotNull Long productVariantId,
            @Min(1) Long quantity
    ) {
    }
}
