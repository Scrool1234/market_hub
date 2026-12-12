package com.example.market_hub.payment.integration.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.Map;

public record YooKassaCreatePaymentResponse(

        @JsonProperty("id")
        String id,

        @JsonProperty("status")
        String status,

        @JsonProperty("paid")
        Boolean paid,

        @JsonProperty("amount")
        YooKassaAmount amount,

        @JsonProperty("confirmation")
        YooKassaConfirmation.Response confirmation,

        @JsonProperty("created_at")
        LocalDateTime createdAt,

        @JsonProperty("description")
        String description,

        @JsonProperty("metadata")
        Map<String, Object> metadata,

        @JsonProperty("refundable")
        Boolean refundable,

        @JsonProperty("test")
        Boolean test

) {

}
