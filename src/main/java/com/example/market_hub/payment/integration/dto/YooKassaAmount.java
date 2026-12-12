package com.example.market_hub.payment.integration.dto;

import java.math.BigDecimal;

public record YooKassaAmount(

        BigDecimal value,
        String currency

) {

}
