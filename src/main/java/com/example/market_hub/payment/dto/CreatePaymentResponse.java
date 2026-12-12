package com.example.market_hub.payment.dto;

public record CreatePaymentResponse(

        Long orderId,
        String confirmationUrl

) {
}
