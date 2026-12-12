package com.example.market_hub.admin.warehouse;

import com.example.market_hub.core.dto.PageResponse;
import com.example.market_hub.warehouse.dto.CreateWarehouseRequest;
import com.example.market_hub.warehouse.dto.UpdateWarehouseRequest;
import com.example.market_hub.warehouse.dto.WarehouseResponse;
import com.example.market_hub.warehouse.service.WarehouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/warehouses")
@RequiredArgsConstructor
public class AdminWarehouseController {

    private final WarehouseService warehouseService;

    @PostMapping
    public ResponseEntity<WarehouseResponse> create(@RequestBody @Valid CreateWarehouseRequest createWarehouseRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(warehouseService.create(createWarehouseRequest));
    }

    @PatchMapping("/{warehouseId}")
    public ResponseEntity<WarehouseResponse> update(@RequestBody @Valid UpdateWarehouseRequest updateWarehouseRequest,
                                                    @PathVariable Long warehouseId) {
        return ResponseEntity.ok(warehouseService.update(warehouseId, updateWarehouseRequest));
    }

    @PatchMapping("/{warehouseId}/activate")
    public ResponseEntity<Void> activate(@PathVariable Long warehouseId) {
        warehouseService.activate(warehouseId);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{warehouseId}/deactivate")
    public ResponseEntity<Void> deactivate(@PathVariable Long warehouseId) {
        warehouseService.deactivate(warehouseId);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<PageResponse<WarehouseResponse>> getAll(@RequestParam(required = false) String name,
                                                                  @RequestParam(required = false) String city,
                                                                  @RequestParam(required = false) Boolean isActive,
                                                                  Pageable pageable) {

        return ResponseEntity.ok(warehouseService.getAll(
                name,
                city,
                isActive,
                pageable
        ));
    }

    @GetMapping("/{warehouseId}")
    public ResponseEntity<WarehouseResponse> getById(@PathVariable Long warehouseId) {
        return ResponseEntity.ok(warehouseService.getById(warehouseId));
    }

}
