package com.sabya.vending.domain.vending.event;


import com.sabya.vending.domain.vending.valueobject.ProductId;
import com.sabya.vending.domain.vending.valueobject.SlotId;
import lombok.Getter;

@Getter
public class InventoryLow extends DomainEvent {
    private final ProductId productId;
    private final SlotId slotId;
    private final int currentQuantity;
    private final int threshold;

    public InventoryLow(String aggregateId, ProductId productId, SlotId slotId,
                        int currentQuantity, int threshold) {
        super(aggregateId);
        this.productId = productId;
        this.slotId = slotId;
        this.currentQuantity = currentQuantity;
        this.threshold = threshold;
    }
}