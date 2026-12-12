package com.example.market_hub.payment.integration.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

@Builder
public record YooKassaRefundPaymentRequest(

        @JsonProperty("amount")
        YooKassaAmount amount,

        @JsonProperty("payment_id")
        String paymentId
) {
}
