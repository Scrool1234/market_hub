package com.example.market_hub.payment.dto;

import com.example.market_hub.catalog.entity.Currency;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record CreatePaymentRequest(

        BigDecimal totalAmount,
        Currency currency,
        Long orderId,
        String idempotenceKey

) {
}
