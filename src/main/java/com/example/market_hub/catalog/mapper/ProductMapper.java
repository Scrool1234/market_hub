package com.example.market_hub.catalog.mapper;

import com.example.market_hub.catalog.dto.product.ProductResponse;
import com.example.market_hub.catalog.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(source = "productVariants", target = "productVariantDTOList")
    ProductResponse toProductResponse(Product product);

}
