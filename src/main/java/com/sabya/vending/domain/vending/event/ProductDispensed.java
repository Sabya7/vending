package com.sabya.vending.domain.vending.event;

import com.sabya.vending.domain.vending.valueobject.ProductId;
import com.sabya.vending.domain.vending.valueobject.SlotId;
import com.sabya.vending.domain.vending.valueobject.TransactionId;
import lombok.Getter;

@Getter
public class ProductDispensed extends DomainEvent {
    private final TransactionId transactionId;
    private final ProductId productId;
    private final SlotId slotId;

    public ProductDispensed(String aggregateId, TransactionId transactionId,
                            ProductId productId, SlotId slotId) {
        super(aggregateId);
        this.transactionId = transactionId;
        this.productId = productId;
        this.slotId = slotId;
    }
}