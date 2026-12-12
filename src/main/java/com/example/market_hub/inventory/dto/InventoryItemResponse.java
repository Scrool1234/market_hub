package com.example.market_hub.inventory.dto;

import lombok.Builder;

@Builder
public record InventoryItemResponse(
        Long id,
        Long warehouseId,
        Long productVariantId,
        Long quantity,
        Long reservedQuantity
){

}
