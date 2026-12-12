package com.example.market_hub.cart.mapper;

import com.example.market_hub.cart.entity.Cart;
import com.example.market_hub.cart.dto.cart.CartResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = CartItemMapper.class)
public interface CartMapper {
    CartResponse toCartResponse(Cart cart);
}
