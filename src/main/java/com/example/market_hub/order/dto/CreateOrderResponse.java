package com.example.market_hub.order.dto;

public record CreateOrderResponse(

        Long orderId,
        String confirmationUrl
) {
}
