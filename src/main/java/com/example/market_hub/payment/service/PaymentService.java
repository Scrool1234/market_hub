package com.example.market_hub.payment.service;

import com.example.market_hub.catalog.entity.Currency;
import com.example.market_hub.core.exception.ResourceNotFoundException;
import com.example.market_hub.inventory.dto.ReleaseInventoryItemRequest;
import com.example.market_hub.inventory.service.InventoryService;
import com.example.market_hub.order.entity.Order;
import com.example.market_hub.order.entity.OrderStatus;
import com.example.market_hub.order.repository.OrderRepository;
import com.example.market_hub.payment.dto.CreatePaymentRequest;
import com.example.market_hub.payment.dto.CreatePaymentResponse;
import com.example.market_hub.payment.dto.RefundPaymentRequest;
import com.example.market_hub.payment.entity.Payment;
import com.example.market_hub.payment.entity.PaymentStatus;
import com.example.market_hub.payment.integration.YooKassaPaymentProvider;
import com.example.market_hub.payment.integration.dto.YooKassaCreatePaymentResponse;
import com.example.market_hub.payment.integration.dto.YooKassaRefundPaymentResponse;
import com.example.market_hub.payment.integration.dto.YooKassaWebhookRequest;
import com.example.market_hub.payment.integration.entity.NotificationEventType;
import com.example.market_hub.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final OrderRepository orderRepository;
    private final InventoryService inventoryService;
    private final PaymentRepository paymentRepository;
    private final YooKassaPaymentProvider yooKassaPaymentProvider;

    public CreatePaymentResponse create(BigDecimal totalAmount, Long orderId) {

        String idempotenceKey = generateIdempotenceKey();

        CreatePaymentRequest createPaymentRequest = CreatePaymentRequest.builder()
                .totalAmount(totalAmount)
                .currency(Currency.RUB)
                .orderId(orderId)
                .idempotenceKey(idempotenceKey)
                .build();

        YooKassaCreatePaymentResponse response = yooKassaPaymentProvider.create(createPaymentRequest);

        Order order = orderRepository.findById(createPaymentRequest.orderId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Order with id %d not found", createPaymentRequest.orderId())
                ));

        Payment payment = Payment.builder()
                .providerPaymentId(response.id())
                .status(PaymentStatus.PENDING)
                .totalAmount(response.amount().value())
                .currency(response.amount().currency())
                .order(order)
                .idempotenceKey(idempotenceKey)
                .build();

        paymentRepository.save(payment);

        return new CreatePaymentResponse(
                createPaymentRequest.orderId(),
                response.confirmation().confirmationUrl()
        );
    }

    public void refund(Long orderId) {

        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Payment for order with id %d not found", orderId)
                ));

        RefundPaymentRequest refundPaymentRequest = RefundPaymentRequest.builder()

                .build();

        YooKassaRefundPaymentResponse response = yooKassaPaymentProvider.refund(refundPaymentRequest);


    }

    @Transactional
    public void handleWebhook(YooKassaWebhookRequest yooKassaWebhookRequest) {

        switch (NotificationEventType.fromValue(yooKassaWebhookRequest.event())) {

            case PAYMENT_SUCCEEDED -> {
                handlePaymentSucceeded(yooKassaWebhookRequest);
            }
            case PAYMENT_CANCELED -> {
                handlePaymentCanceled(yooKassaWebhookRequest);
            }
            case REFUND_SUCCEEDED -> {
                handleRefundSucceeded(yooKassaWebhookRequest);
            }

        }

    }

    // Успешеый вебхук
    private void handlePaymentSucceeded(YooKassaWebhookRequest yooKassaWebhookRequest) {

        Payment payment = getPayment(yooKassaWebhookRequest.webhookObject().id());
        Order order = payment.getOrder();

        payment.setStatus(PaymentStatus.SUCCEEDED);
        order.setStatus(OrderStatus.PAID);

    }

    // Отмена заказа
    private void handlePaymentCanceled(YooKassaWebhookRequest yooKassaWebhookRequest) {

        Payment payment = getPayment(yooKassaWebhookRequest.webhookObject().id());
        Order order = payment.getOrder();

        payment.setStatus(PaymentStatus.FAILED);
        order.setStatus(OrderStatus.CANCELED);

        inventoryService.release(
                ReleaseInventoryItemRequest.builder()
                        .orderId(order.getId())
                        .build()
        );

    }

    // Возврат заказа
    private void handleRefundSucceeded(YooKassaWebhookRequest yooKassaWebhookRequest) {

        Payment payment = getPayment(yooKassaWebhookRequest.webhookObject().id());
        Order order = payment.getOrder();

        payment.setStatus(PaymentStatus.REFUNDED);
        order.setStatus(OrderStatus.REFUNDED);

        inventoryService.release(
                ReleaseInventoryItemRequest.builder()
                        .orderId(order.getId())
                        .build()
        );

    }

    private Payment getPayment(String paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Payment with id %s not found", paymentId)
                ));
    }

    private String generateIdempotenceKey() {
        return UUID.randomUUID().toString();
    }

}
