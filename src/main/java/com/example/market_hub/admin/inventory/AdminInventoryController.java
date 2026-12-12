package com.example.market_hub.admin.inventory;

import com.example.market_hub.inventory.dto.AdjustInventoryItemRequest;
import com.example.market_hub.inventory.dto.InventoryItemResponse;
import com.example.market_hub.inventory.dto.ReceiveInventoryItemRequest;
import com.example.market_hub.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/admin/inventory")
@RequiredArgsConstructor
public class AdminInventoryController {

    private final InventoryService inventoryService;

    @PostMapping("/receive")
    public ResponseEntity<InventoryItemResponse> receive(@RequestBody @Valid ReceiveInventoryItemRequest receiveInventoryItemRequest) {
        return ResponseEntity.ok(inventoryService.receive(receiveInventoryItemRequest));
    }

    @PostMapping("/adjust")
    public ResponseEntity<InventoryItemResponse> adjust(@RequestBody AdjustInventoryItemRequest adjustInventoryItemRequest) {
        return ResponseEntity.ok(inventoryService.adjust(adjustInventoryItemRequest));
    }

}
