package com.example.market_hub.inventory.repository;

import com.example.market_hub.inventory.entity.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<InventoryItem, Long> {
    Optional<InventoryItem> findByWarehouseIdAndProductVariantId(Long warehouseId, Long productVariantId);

    @Query("select i from InventoryItem i where i.productVariant.id = :productVariantId and (i.quantity - i.reservedQuantity) > 0")
    List<InventoryItem> findAvailableInventory(@Param("productVariantId") Long productVariantId);
}
