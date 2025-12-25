package com.sabya.vending.infrastructure.persistence.repository;

import com.sabya.vending.domain.inventory.aggregate.SlotStatus;
import com.sabya.vending.infrastructure.persistence.entity.SlotInventoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaSlotInventoryRepository extends JpaRepository<SlotInventoryEntity, String> {

    Optional<SlotInventoryEntity> findBySlotId(String slotId);

    List<SlotInventoryEntity> findByProductId(UUID productId);

    List<SlotInventoryEntity> findByStatus(SlotStatus status);

    @Query("SELECT s FROM SlotInventoryEntity s WHERE s.availableQuantity <= s.lowStockThreshold AND s.status = 'ACTIVE'")
    List<SlotInventoryEntity> findLowStockSlots();

}
