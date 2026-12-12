package com.example.market_hub.payment.integration;

import com.example.market_hub.payment.dto.CreatePaymentRequest;
import com.example.market_hub.payment.dto.RefundPaymentRequest;
import com.example.market_hub.payment.integration.dto.YooKassaCreatePaymentResponse;
import com.example.market_hub.payment.integration.dto.YooKassaRefundPaymentResponse;

public interface PaymentProvider {

    YooKassaCreatePaymentResponse create(CreatePaymentRequest createPaymentRequest);
    YooKassaRefundPaymentResponse refund(RefundPaymentRequest refundPaymentRequest);

}
