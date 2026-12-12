package com.example.market_hub.catalog.mapper;

import com.example.market_hub.catalog.dto.productVariant.ProductVariantResponse;
import com.example.market_hub.catalog.entity.ProductVariant;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductVariantMapper {
    ProductVariantResponse toProductVariantResponse(ProductVariant productVariant);
}
