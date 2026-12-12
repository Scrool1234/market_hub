package com.example.market_hub.order.dto;

import com.example.market_hub.order.entity.OrderItem;
import com.example.market_hub.order.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(

        Long id,
        BigDecimal totalAmount,
        OrderStatus orderStatus,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<OrderItem> orderItems

) {
}
