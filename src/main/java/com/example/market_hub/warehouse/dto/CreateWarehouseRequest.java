package com.example.market_hub.warehouse.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateWarehouseRequest(

        @NotBlank
        String name,

        @NotBlank
        String code,

        @NotBlank
        @Size(max = 255)
        String description,

        @NotBlank
        String country,

        @NotBlank
        String city,

        @NotBlank
        String street

) {
}
