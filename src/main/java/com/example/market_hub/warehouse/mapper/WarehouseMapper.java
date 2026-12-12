package com.example.market_hub.warehouse.mapper;

import com.example.market_hub.warehouse.dto.WarehouseResponse;
import com.example.market_hub.warehouse.entity.Warehouse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface WarehouseMapper {

    WarehouseResponse toWarehouseResponse(Warehouse warehouse);
}
