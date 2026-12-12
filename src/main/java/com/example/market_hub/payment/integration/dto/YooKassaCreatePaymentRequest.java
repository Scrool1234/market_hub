package com.example.market_hub.payment.integration.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

@Builder
public record YooKassaCreatePaymentRequest(

        @JsonProperty("amount")
        YooKassaAmount amount,

        @JsonProperty("capture")
        Boolean capture,

        @JsonProperty("confirmation")
        YooKassaConfirmation.Request confirmation,

        @JsonProperty("description")
        String description

) {

}
