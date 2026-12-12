package com.example.market_hub.order.mapper;

import com.example.market_hub.order.dto.OrderResponse;
import com.example.market_hub.order.entity.Order;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    OrderResponse toOrderResponse(Order order);
}
