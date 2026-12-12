package com.example.market_hub.cart.mapper;

import com.example.market_hub.cart.dto.cartItem.CartItemResponse;
import com.example.market_hub.cart.entity.CartItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CartItemMapper {

    @Mapping(target = "productVariantId", source = "productVariant.id")
    @Mapping(target = "productId",        source = "productVariant.product.id")
    @Mapping(target = "name",             source = "productVariant.product.name")
    @Mapping(target = "price",            source = "productVariant.product.price")
    @Mapping(target = "color",            source = "productVariant.color")
    @Mapping(target = "size",             source = "productVariant.size")
    CartItemResponse toCartItemResponse(CartItem cartItem);

}
