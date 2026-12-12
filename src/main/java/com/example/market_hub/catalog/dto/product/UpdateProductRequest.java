package com.example.market_hub.catalog.dto.product;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record UpdateProductRequest(

        @NotBlank
        String name,

        @Size(max = 255)
        String description,

        @Min(1)
        @NotNull
        BigDecimal price,

        Long categoryId

) {
}
