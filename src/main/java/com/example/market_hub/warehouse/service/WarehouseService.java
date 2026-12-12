package com.example.market_hub.warehouse.service;

import com.example.market_hub.core.dto.PageResponse;
import com.example.market_hub.core.exception.ResourceNotFoundException;
import com.example.market_hub.warehouse.dto.CreateWarehouseRequest;
import com.example.market_hub.warehouse.dto.UpdateWarehouseRequest;
import com.example.market_hub.warehouse.dto.WarehouseResponse;
import com.example.market_hub.warehouse.entity.Warehouse;
import com.example.market_hub.warehouse.mapper.WarehouseMapper;
import com.example.market_hub.warehouse.repository.WarehouseRepository;
import com.example.market_hub.warehouse.repository.specification.WarehouseSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final WarehouseMapper warehouseMapper;
    private final WarehouseRepository warehouseRepository;

    public WarehouseResponse create(CreateWarehouseRequest createWarehouseRequest) {

        Warehouse warehouse = Warehouse.builder()
                .name(createWarehouseRequest.name())
                .description(createWarehouseRequest.description())
                .code(createWarehouseRequest.code())
                .country(createWarehouseRequest.country())
                .city(createWarehouseRequest.city())
                .street(createWarehouseRequest.street())
                .active(true)
                .build();

        Warehouse savedWarehouse = warehouseRepository.save(warehouse);
        log.info("Warehouse with id {} created successfully", savedWarehouse.getId());
        return warehouseMapper.toWarehouseResponse(savedWarehouse);
    }

    public WarehouseResponse update(Long warehouseId, UpdateWarehouseRequest updateWarehouseRequest) {

        Warehouse warehouse = getWarehouse(warehouseId);

        if(updateWarehouseRequest.name() != null) {
            warehouse.setName(updateWarehouseRequest.name());
        }

        if(updateWarehouseRequest.description() != null) {
            warehouse.setDescription(updateWarehouseRequest.description());
        }

        if(updateWarehouseRequest.country() != null) {
            warehouse.setCountry(updateWarehouseRequest.country());
        }

        if(updateWarehouseRequest.city() != null) {
            warehouse.setCity(updateWarehouseRequest.city());
        }

        if(updateWarehouseRequest.street() != null) {
            warehouse.setStreet(updateWarehouseRequest.street());
        }

        Warehouse updatedWarehouse = warehouseRepository.save(warehouse);
        log.info("Warehouse with id {} updated successfully", updatedWarehouse.getId());
        return warehouseMapper.toWarehouseResponse(updatedWarehouse);
    }

    public void activate(Long warehouseId) {

        Warehouse warehouse = getWarehouse(warehouseId);

        if(warehouse.getActive()) {
            throw new IllegalArgumentException();
        }

        warehouse.setActive(true);
        warehouseRepository.save(warehouse);
    }

    public void deactivate(Long warehouseId) {

        Warehouse warehouse = getWarehouse(warehouseId);

        if(!warehouse.getActive()) {
            throw new IllegalArgumentException();
        }

        warehouse.setActive(false);
        warehouseRepository.save(warehouse);
    }

    public PageResponse<WarehouseResponse> getAll(String name,
                                                  String city,
                                                  Boolean active,
                                                  Pageable pageable) {

        Specification<Warehouse> warehouseSpecification = WarehouseSpecification.conjunction();
        if(name != null) warehouseSpecification = warehouseSpecification.and(WarehouseSpecification.name(name));
        if(city != null) warehouseSpecification = warehouseSpecification.and(WarehouseSpecification.city(city));
        if(active != null) warehouseSpecification = warehouseSpecification.and(WarehouseSpecification.active(active));

        Page<WarehouseResponse> page = warehouseRepository.findAll(warehouseSpecification, pageable).map(warehouseMapper::toWarehouseResponse);

        return PageResponse.<WarehouseResponse>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .build();

    }

    public WarehouseResponse getById(Long warehouseId) {
        return warehouseMapper.toWarehouseResponse(getWarehouse(warehouseId));
    }

    private Warehouse getWarehouse(Long warehouseId) {
        return warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Warehouse with id %s not found", warehouseId)
                ));
    }

}
