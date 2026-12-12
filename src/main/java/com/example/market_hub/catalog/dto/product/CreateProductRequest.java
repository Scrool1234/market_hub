package com.example.market_hub.catalog.dto.product;

import com.example.market_hub.catalog.dto.productVariant.CreateProductVariantRequest;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

public record CreateProductRequest(

        @Size(max = 30)
        @NotBlank(message = "Название продукта не должно быть пустым")
        String name,

        @Size(max = 255)
        String description,

        Long categoryId,

        @Min(1)
        @NotNull
        BigDecimal price,

        List<CreateProductVariantRequest> productVariantDTOList

) {

}
