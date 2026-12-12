package com.example.market_hub.payment.integration.entity;

import com.example.market_hub.core.exception.NotSupportedYooKassaEvent;

public enum NotificationEventType {

    PAYMENT_SUCCEEDED("payment.succeeded"),
    PAYMENT_CANCELED("payment.canceled"),
    REFUND_SUCCEEDED("refund.succeeded");

    private final String value;

    NotificationEventType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static NotificationEventType fromValue(String value) {
        for(NotificationEventType notificationEventType: NotificationEventType.values()) {
            if(notificationEventType.getValue().equals(value)) {
                return notificationEventType;
            }
        }
        throw new NotSupportedYooKassaEvent("Unsupported YooKassa event: " + value);
    }
}
