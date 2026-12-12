package com.example.market_hub.payment.integration.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record YooKassaWebhookRequest(

        @JsonProperty("type")
        String type,

        @JsonProperty("event")
        String event,

        @JsonProperty("object")
        WebhookObject webhookObject,

        @JsonProperty("description")
        String description

) {

    public record WebhookObject(

            String id,
            YooKassaAmount amount

    ) {

    }

}
