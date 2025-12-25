package com.sabya.vending.domain.vending.event;

import com.sabya.vending.domain.vending.valueobject.Money;
import com.sabya.vending.domain.vending.valueobject.ProductId;
import com.sabya.vending.domain.vending.valueobject.SlotId;
import com.sabya.vending.domain.vending.valueobject.TransactionId;
import lombok.Getter;

@Getter
public class TransactionCompleted extends DomainEvent {
    private final TransactionId transactionId;
    private final ProductId productId;
    private final SlotId slotId;
    private final Money amountPaid;
    private final Money changeReturned;

    public TransactionCompleted(String aggregateId, TransactionId transactionId,
                                ProductId productId, SlotId slotId,
                                Money amountPaid, Money changeReturned) {
        super(aggregateId);
        this.transactionId = transactionId;
        this.productId = productId;
        this.slotId = slotId;
        this.amountPaid = amountPaid;
        this.changeReturned = changeReturned;
    }
}
