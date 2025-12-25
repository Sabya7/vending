package com.sabya.vending.domain.cash.valueobject;

import com.sabya.vending.domain.vending.valueobject.Denomination;
import com.sabya.vending.domain.vending.valueobject.Money;
import lombok.Value;

@Value
public class DenominationQuantity {
    Denomination denomination;
    int quantity;

    private DenominationQuantity(Denomination denomination, int quantity) {
        if (denomination == null) {
            throw new IllegalArgumentException("Denomination cannot be null");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative: " + quantity);
        }
        this.denomination = denomination;
        this.quantity = quantity;
    }

    public static DenominationQuantity of(Denomination denomination, int quantity) {
        return new DenominationQuantity(denomination, quantity);
    }

    public Money getTotalValue() {
        return denomination.toMoney().multiply(quantity);
    }
}