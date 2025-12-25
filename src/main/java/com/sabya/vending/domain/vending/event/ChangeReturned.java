package com.sabya.vending.domain.vending.event;

import com.sabya.vending.domain.vending.valueobject.Denomination;
import com.sabya.vending.domain.vending.valueobject.Money;
import com.sabya.vending.domain.vending.valueobject.TransactionId;
import lombok.Getter;

import java.util.Map;

@Getter
public class ChangeReturned extends DomainEvent {
    private final TransactionId transactionId;
    private final Money changeAmount;
    private final Map<Denomination, Integer> denominations;

    public ChangeReturned(String aggregateId, TransactionId transactionId,
                          Money changeAmount, Map<Denomination, Integer> denominations) {
        super(aggregateId);
        this.transactionId = transactionId;
        this.changeAmount = changeAmount;
        this.denominations = Map.copyOf(denominations);
    }
}
