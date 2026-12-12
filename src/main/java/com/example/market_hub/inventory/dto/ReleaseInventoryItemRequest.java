package com.example.market_hub.inventory.dto;

import lombok.Builder;

@Builder
public record ReleaseInventoryItemRequest(Long orderId) {
}
