package com.example.market_hub.payment.controller;

import com.example.market_hub.payment.integration.dto.YooKassaWebhookRequest;
import com.example.market_hub.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/webhooks/yookassa")
    public ResponseEntity<Void> handleWebhook(@RequestBody YooKassaWebhookRequest yooKassaWebhookRequest) {
        paymentService.handleWebhook(yooKassaWebhookRequest);
        return ResponseEntity.ok().build();
    }

}
