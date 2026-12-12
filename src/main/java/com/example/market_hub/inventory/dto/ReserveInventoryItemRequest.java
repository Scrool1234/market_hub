package com.example.market_hub.inventory.dto;

import lombok.Builder;

@Builder
public record ReserveInventoryItemRequest(Long orderId){
}
