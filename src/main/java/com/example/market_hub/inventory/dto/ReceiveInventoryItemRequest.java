package com.example.market_hub.inventory.dto;

import jakarta.validation.constraints.Min;

public record ReceiveInventoryItemRequest(

        Long warehouseId,

        Long productVariantId,

        @Min(1)
        Long quantity
) {
}
