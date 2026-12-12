package com.example.market_hub.inventory.service;

import com.example.market_hub.catalog.entity.ProductVariant;
import com.example.market_hub.catalog.repository.ProductVariantRepository;
import com.example.market_hub.core.exception.InsufficientStockException;
import com.example.market_hub.core.exception.ResourceNotFoundException;
import com.example.market_hub.inventory.dto.ReleaseInventoryItemRequest;
import com.example.market_hub.inventory.dto.AdjustInventoryItemRequest;
import com.example.market_hub.inventory.dto.InventoryItemResponse;
import com.example.market_hub.inventory.dto.ReceiveInventoryItemRequest;
import com.example.market_hub.inventory.dto.ReserveInventoryItemRequest;
import com.example.market_hub.inventory.entity.InventoryItem;
import com.example.market_hub.inventory.entity.InventoryReservation;
import com.example.market_hub.inventory.mapper.InventoryMapper;
import com.example.market_hub.inventory.repository.InventoryRepository;
import com.example.market_hub.inventory.repository.InventoryReservationRepository;
import com.example.market_hub.order.entity.Order;
import com.example.market_hub.order.repository.OrderRepository;
import com.example.market_hub.warehouse.entity.Warehouse;
import com.example.market_hub.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryMapper inventoryMapper;
    private final OrderRepository orderRepository;
    private final InventoryRepository inventoryRepository;
    private final WarehouseRepository warehouseRepository;
    private final ProductVariantRepository productVariantRepository;
    private final InventoryReservationRepository inventoryReservationRepository;

    @Transactional // поступление товаров
    public InventoryItemResponse receive(ReceiveInventoryItemRequest receiveInventoryItemRequest) {

        InventoryItem inventoryItem = getOrCreateInventoryItem(receiveInventoryItemRequest.warehouseId(), receiveInventoryItemRequest.productVariantId());
        inventoryItem.setQuantity(inventoryItem.getQuantity() + receiveInventoryItemRequest.quantity());

        InventoryItem savedInventoryItem = inventoryRepository.save(inventoryItem);

        log.info(
                "Receipt of product variants: variantId={}, warehouseId={}, quantity={}",
                receiveInventoryItemRequest.productVariantId(),
                receiveInventoryItemRequest.warehouseId(),
                receiveInventoryItemRequest.quantity()
        );

        return inventoryMapper.toInventoryItemResponse(savedInventoryItem);

    }

    @Transactional // изменение текущего остатка товара
    public InventoryItemResponse adjust(AdjustInventoryItemRequest adjustInventoryItemRequest) {

        InventoryItem inventoryItem = getInventoryItem(adjustInventoryItemRequest.warehouseId(), adjustInventoryItemRequest.productVariantId());

        if(inventoryItem.getQuantity() + adjustInventoryItemRequest.quantity() < inventoryItem.getReservedQuantity()) {
            throw new InsufficientStockException(
                    "Quantity cannot be less than reserved quantity"
            );
        }

        inventoryItem.setQuantity(inventoryItem.getQuantity() + adjustInventoryItemRequest.quantity());
        InventoryItem savedInventoryItem = inventoryRepository.save(inventoryItem);

        log.info(
                "Adjust product variant stock: variantId={}, warehouseId={}, quantity={}",
                adjustInventoryItemRequest.productVariantId(),
                adjustInventoryItemRequest.warehouseId(),
                adjustInventoryItemRequest.quantity()
        );

        return inventoryMapper.toInventoryItemResponse(savedInventoryItem);

    }

    @Transactional // резервирование товаров
    public void reserve(ReserveInventoryItemRequest reserveInventoryItemRequest) {

        Order order = orderRepository.findById(reserveInventoryItemRequest.orderId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                String.format("Order with id %d not found", reserveInventoryItemRequest.orderId())
                        ));

        order.getOrderItems().forEach(orderItem -> {

            List<InventoryItem> availableInventoryItems = findAvailableInventory(orderItem.getProductVariant().getId());
            List<InventoryReservation> reservations = new ArrayList<>();

            long remaining = orderItem.getQuantity();
            long available = availableInventoryItems.stream().mapToLong(x -> x.getQuantity() - x.getReservedQuantity()).sum();

            if(available < remaining) {
                throw new InsufficientStockException(
                        String.format(
                                "Insufficient stock for product variant %d. Requested: %d",
                                orderItem.getProductVariant().getId(),
                                orderItem.getQuantity()
                        )
                );
            }

            for(InventoryItem inventoryItem: availableInventoryItems) {

                if(remaining <= 0) {
                    break;
                }

                long availableQuantity  = inventoryItem.getQuantity() - inventoryItem.getReservedQuantity();
                long quantityToReserve = Math.min(availableQuantity, remaining);

                inventoryItem.setReservedQuantity(inventoryItem.getReservedQuantity() + quantityToReserve);

                InventoryReservation inventoryReservation = InventoryReservation.builder()
                        .quantity(quantityToReserve)
                        .orderId(orderItem.getOrder().getId())
                        .build();

                reservations.add(inventoryReservation);

                remaining -= quantityToReserve;

            }

            inventoryRepository.saveAll(availableInventoryItems);
            inventoryReservationRepository.saveAll(reservations);

            log.info(
                    "Inventory reserved: variantId={}, quantity={}",
                    orderItem.getProductVariant().getId(),
                    orderItem.getQuantity()
            );

        });
    }

    @Transactional // Отмена резервирования товаров (подумать как откатить зарезервированные товары)
    public void release(ReleaseInventoryItemRequest releaseInventoryItemRequest) {

        List<InventoryReservation> reservations = inventoryReservationRepository.findAllByOrderId(releaseInventoryItemRequest.orderId());
        List<InventoryItem> inventoryItems = new ArrayList<>();

        reservations.forEach(inventoryReservation -> {

            InventoryItem inventoryItem = inventoryReservation.getInventoryItem();

            if(inventoryItem.getReservedQuantity() < inventoryReservation.getQuantity()) {
                throw new IllegalArgumentException(
                        String.format("Invalid reservation for orderId=%d", releaseInventoryItemRequest.orderId())
                );
            }

            inventoryItem.setReservedQuantity(
                    inventoryItem.getReservedQuantity() - inventoryReservation.getQuantity()
            );

            inventoryItems.add(inventoryItem);

        });

        inventoryRepository.saveAll(inventoryItems);
        inventoryReservationRepository.deleteAll(reservations);

        log.info(
                "Inventory released for orderId={}",
                releaseInventoryItemRequest.orderId()
        );

    }

    // поиск товара в наличии
    private List<InventoryItem> findAvailableInventory(Long productVariantId) {
        return inventoryRepository.findAvailableInventory(productVariantId);
    }

    private InventoryItem getInventoryItem(Long warehouseId, Long productVariantId) {
        return inventoryRepository.findByWarehouseIdAndProductVariantId(warehouseId, productVariantId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("InventoryItem for product variant with id %s not found", productVariantId)
                ));
    }

    private InventoryItem getOrCreateInventoryItem(Long warehouseId, Long productVariantId) {
        return inventoryRepository.findByWarehouseIdAndProductVariantId(warehouseId, productVariantId)
                .orElseGet(() -> {

                    ProductVariant productVariant = productVariantRepository.findById(productVariantId)
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    String.format("ProductVariant with id %s not found", productVariantId)
                            ));

                    Warehouse warehouse = warehouseRepository.findById(warehouseId)
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    String.format("Warehouse with id %s not found", warehouseId)
                            ));

                    InventoryItem inventoryItem = InventoryItem.builder()
                            .productVariant(productVariant)
                            .quantity(0L)
                            .reservedQuantity(0L)
                            .warehouse(warehouse)
                            .build();

                    return inventoryRepository.save(inventoryItem);
                });
    }

}
