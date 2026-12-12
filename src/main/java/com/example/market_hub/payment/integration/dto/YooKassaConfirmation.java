package com.example.market_hub.payment.integration.dto;

public record YooKassaConfirmation(
) {

    public record Request(String type, String returnUrl) {
    }

    public record Response(String type, String confirmationUrl) {
    }

}
