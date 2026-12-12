package com.example.market_hub.payment.integration;

import com.example.market_hub.core.exception.PaymentProviderException;
import com.example.market_hub.payment.dto.CreatePaymentRequest;
import com.example.market_hub.payment.dto.RefundPaymentRequest;
import com.example.market_hub.payment.integration.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URI;

@Service
@RequiredArgsConstructor
public class YooKassaPaymentProvider implements PaymentProvider {

    @Value("${app.yookassa.shop-id}")
    private String shopId;

    @Value("${app.yookassa.secret-key}")
    private String secretKey;

    @Value("${app.yookassa.url}")
    private String providerUrl;

    @Value("${app.yookassa.return-url}")
    private String returnUrl;

    private final RestTemplate restTemplate;

    @Override
    public YooKassaCreatePaymentResponse create(CreatePaymentRequest createPaymentRequest) {

        String url = providerUrl + "/payments";

        HttpHeaders httpHeaders = prepareHttpHeaders(createPaymentRequest.idempotenceKey());

        YooKassaCreatePaymentRequest request = YooKassaCreatePaymentRequest.builder()
                .amount(
                        new YooKassaAmount(
                                createPaymentRequest.totalAmount(),
                                createPaymentRequest.currency().name()
                        )
                )
                .capture(Boolean.TRUE)
                .confirmation(
                        new YooKassaConfirmation.Request("redirect", returnUrl)
                )
                .description(String.format("Оплата заказа %d", createPaymentRequest.orderId()))
                .build();

        RequestEntity<YooKassaCreatePaymentRequest> requestEntity = new RequestEntity<>(
                request,
                httpHeaders,
                HttpMethod.POST,
                URI.create(url)
        );

        ResponseEntity<YooKassaCreatePaymentResponse> response =  restTemplate.exchange(requestEntity, YooKassaCreatePaymentResponse.class);

        if (response.getBody() == null) {
            throw new PaymentProviderException(
                    "Empty response from YooKassa"
            );
        }

        return response.getBody();
    }

    @Override
    public YooKassaRefundPaymentResponse refund(RefundPaymentRequest refundPaymentRequest) {

        String url = providerUrl + "/refunds";

        HttpHeaders httpHeaders = prepareHttpHeaders(refundPaymentRequest.idempotenceKey());



        return null;
    }


    private HttpHeaders prepareHttpHeaders(String idempotenceKey) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setBasicAuth(shopId, secretKey);
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        httpHeaders.add("Idempotence-Key", idempotenceKey);
        return httpHeaders;
    }

}
