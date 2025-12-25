package com.sabya.vending.domain.vending.event;

import com.sabya.vending.domain.vending.valueobject.Money;
import com.sabya.vending.domain.vending.valueobject.TransactionId;
import lombok.Getter;

@Getter
public class MoneyInserted extends DomainEvent{
    private final Money amount;
    private final TransactionId transactionId;

    public MoneyInserted(String aggregateId, Money amount, TransactionId transactionId) {
        super(aggregateId);
        this.amount = amount;
        this.transactionId = transactionId;
    }
}
