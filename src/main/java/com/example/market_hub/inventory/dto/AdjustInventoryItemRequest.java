package com.example.market_hub.inventory.dto;


public record AdjustInventoryItemRequest(

        Long warehouseId,
        Long productVariantId,
        Long quantity

) {

}
