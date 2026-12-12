package com.example.market_hub.payment.integration.dto;

import com.example.market_hub.payment.entity.PaymentStatus;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public record YooKassaRefundPaymentResponse(

         @JsonProperty("id")
         String id,

         @JsonProperty("status")
         PaymentStatus status,

         @JsonProperty("amount")
         YooKassaAmount amount,

         @JsonProperty("created_at")
         LocalDateTime createdAt,

         @JsonProperty("payment_id")
         String paymentId

) {
}
