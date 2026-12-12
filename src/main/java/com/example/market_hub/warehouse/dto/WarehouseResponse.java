package com.example.market_hub.warehouse.dto;

import lombok.Builder;

@Builder
public record WarehouseResponse(

        String name,
        String description,
        String code,
        String country,
        String city,
        String street

) {
}
