package com.sabya.vending.domain.inventory.aggregate;

import com.sabya.vending.domain.vending.event.DomainEvent;
import com.sabya.vending.domain.vending.event.InventoryLow;
import com.sabya.vending.domain.vending.valueobject.ProductId;
import com.sabya.vending.domain.vending.valueobject.SlotId;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
public class SlotInventory {
    private final SlotId slotId;
    private final ProductId productId;
    private final int availableQuantity;
    private final SlotStatus status;
    private final int lowStockThreshold;
    private final long version;
    private final List<DomainEvent> domainEvents;

    private SlotInventory(SlotId slotId, ProductId productId, int availableQuantity,
                          SlotStatus status, int lowStockThreshold, long version,
                          List<DomainEvent> domainEvents) {
        if (slotId == null) {
            throw new IllegalArgumentException("SlotId cannot be null");
        }
        if (productId == null) {
            throw new IllegalArgumentException("ProductId cannot be null");
        }
        if (availableQuantity < 0) {
            throw new IllegalArgumentException("Available quantity cannot be negative");
        }
        if (status == null) {
            throw new IllegalArgumentException("Slot status cannot be null");
        }
        if (lowStockThreshold < 0) {
            throw new IllegalArgumentException("Low stock threshold cannot be negative");
        }
        this.slotId = slotId;
        this.productId = productId;
        this.availableQuantity = availableQuantity;
        this.status = status;
        this.lowStockThreshold = lowStockThreshold;
        this.version = version;
        this.domainEvents = domainEvents != null ? new ArrayList<>(domainEvents) : new ArrayList<>();
    }

    public static SlotInventory create(SlotId slotId, ProductId productId,
                                       int initialQuantity, int lowStockThreshold) {
        SlotStatus status = initialQuantity > 0 ? SlotStatus.ACTIVE : SlotStatus.OUT_OF_STOCK;
        return new SlotInventory(slotId, productId, initialQuantity, status,
                lowStockThreshold, 0, null);
    }

    public static SlotInventory of(SlotId slotId, ProductId productId, int availableQuantity,
                                   SlotStatus status, int lowStockThreshold, long version) {
        return new SlotInventory(slotId, productId, availableQuantity, status,
                lowStockThreshold, version, null);
    }

    public List<DomainEvent> getDomainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }

    public void clearDomainEvents() {
        domainEvents.clear();
    }

    public boolean isAvailable() {
        return status == SlotStatus.ACTIVE && availableQuantity > 0;
    }

    public boolean isOutOfStock() {
        return availableQuantity == 0 || status == SlotStatus.OUT_OF_STOCK;
    }

    public boolean isLowStock() {
        return availableQuantity <= lowStockThreshold && availableQuantity > 0;
    }

    public SlotInventory decrementQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive: " + quantity);
        }
        if (status != SlotStatus.ACTIVE) {
            throw new IllegalStateException("Cannot decrement quantity: slot is not active");
        }
        if (availableQuantity < quantity) {
            throw new IllegalArgumentException(
                    "Insufficient quantity: requested " + quantity +
                            ", available " + availableQuantity);
        }

        int newQuantity = availableQuantity - quantity;
        SlotStatus newStatus = newQuantity == 0 ? SlotStatus.OUT_OF_STOCK : SlotStatus.ACTIVE;

        SlotInventory updated = new SlotInventory(slotId, productId, newQuantity, newStatus,
                lowStockThreshold, version + 1, new ArrayList<>());
        
        if (updated.isLowStock() && updated.status == SlotStatus.ACTIVE) {
            updated.domainEvents.add(new InventoryLow(
                    slotId.getValue(),
                    productId,
                    slotId,
                    newQuantity,
                    lowStockThreshold
            ));
        }
        
        return updated;
    }

    public SlotInventory incrementQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive: " + quantity);
        }
        if (status == SlotStatus.FAULTY) {
            throw new IllegalStateException("Cannot increment quantity: slot is faulty");
        }

        int newQuantity = availableQuantity + quantity;
        SlotStatus newStatus = SlotStatus.ACTIVE;

        SlotInventory updated = new SlotInventory(slotId, productId, newQuantity, newStatus,
                lowStockThreshold, version + 1, new ArrayList<>());
        
        if (updated.isLowStock() && updated.status == SlotStatus.ACTIVE) {
            updated.domainEvents.add(new InventoryLow(
                    slotId.getValue(),
                    productId,
                    slotId,
                    newQuantity,
                    lowStockThreshold
            ));
        }
        
        return updated;
    }

    public SlotInventory markFaulty(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Fault reason cannot be null or blank");
        }
        return new SlotInventory(slotId, productId, availableQuantity,
                SlotStatus.FAULTY, lowStockThreshold, version + 1, new ArrayList<>());
    }

    public SlotInventory markActive() {
        if (availableQuantity == 0) {
            throw new IllegalStateException("Cannot mark active: slot is out of stock");
        }
        return new SlotInventory(slotId, productId, availableQuantity,
                SlotStatus.ACTIVE, lowStockThreshold, version + 1, new ArrayList<>());
    }

    public SlotInventory updateLowStockThreshold(int threshold) {
        if (threshold < 0) {
            throw new IllegalArgumentException("Low stock threshold cannot be negative");
        }
        return new SlotInventory(slotId, productId, availableQuantity, status,
                threshold, version + 1, new ArrayList<>());
    }

    public boolean shouldPublishLowStockEvent() {
        return isLowStock() && status == SlotStatus.ACTIVE;
    }
}