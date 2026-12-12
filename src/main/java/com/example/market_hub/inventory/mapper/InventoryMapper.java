package com.example.market_hub.inventory.mapper;

import com.example.market_hub.inventory.dto.InventoryItemResponse;
import com.example.market_hub.inventory.entity.InventoryItem;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface InventoryMapper {

    InventoryItemResponse toInventoryItemResponse(InventoryItem inventoryItem);

}
