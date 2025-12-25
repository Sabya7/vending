package com.sabya.vending.domain.inventory.repository;

import com.sabya.vending.domain.inventory.aggregate.SlotInventory;
import com.sabya.vending.domain.vending.valueobject.ProductId;
import com.sabya.vending.domain.vending.valueobject.SlotId;

import java.util.List;
import java.util.Optional;

public interface SlotInventoryRepository {
    Optional<SlotInventory> findBySlotId(SlotId slotId);
    List<SlotInventory> findByProductId(ProductId productId);
    List<SlotInventory> findAll();
    SlotInventory save(SlotInventory slotInventory);
    void delete(SlotId slotId);
}