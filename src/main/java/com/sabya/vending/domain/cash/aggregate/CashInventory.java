package com.sabya.vending.domain.cash.aggregate;

import com.sabya.vending.domain.cash.service.ChangeCalculator;
import com.sabya.vending.domain.vending.valueobject.Denomination;
import com.sabya.vending.domain.vending.valueobject.Money;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
public class CashInventory {
    private final UUID id;
    private final Map<Denomination, Integer> denominations;
    private final long version;

    private CashInventory(UUID id, Map<Denomination, Integer> denominations, long version) {
        if (id == null) {
            throw new IllegalArgumentException("CashInventory ID cannot be null");
        }
        this.id = id;
        this.denominations = Map.copyOf(denominations);
        this.version = version;
    }

    public static CashInventory create(UUID id) {
        return new CashInventory(id, new HashMap<>(), 0);
    }
    
    public static CashInventory create() {
        return new CashInventory(UUID.randomUUID(), new HashMap<>(), 0);
    }

    public static CashInventory of(UUID id, Map<Denomination, Integer> denominations, long version) {
        return new CashInventory(id, denominations, version);
    }

    public Money getTotalValue() {
        return denominations.entrySet().stream()
                .map(entry -> entry.getKey().toMoney().multiply(entry.getValue()))
                .reduce(Money.ZERO, Money::add);
    }

    public int getQuantity(Denomination denomination) {
        return denominations.getOrDefault(denomination, 0);
    }

    public CashInventory addCash(Denomination denomination, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive: " + quantity);
        }

        Map<Denomination, Integer> updated = new HashMap<>(denominations);
        updated.put(denomination, updated.getOrDefault(denomination, 0) + quantity);

        return new CashInventory(id, updated, version + 1);
    }

    public CashInventory removeCash(Denomination denomination, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive: " + quantity);
        }

        int currentQuantity = getQuantity(denomination);
        if (currentQuantity < quantity) {
            throw new IllegalArgumentException(
                    "Insufficient cash: requested " + quantity +
                            ", available " + currentQuantity);
        }

        Map<Denomination, Integer> updated = new HashMap<>(denominations);
        updated.put(denomination, currentQuantity - quantity);

        return new CashInventory(id, updated, version + 1);
    }

    public boolean canMakeChange(Money amount, ChangeCalculator changeCalculator) {
        return changeCalculator.canMakeChange(amount, denominations);
    }

    public Map<Denomination, Integer> calculateChange(Money amount, ChangeCalculator changeCalculator) {
        return changeCalculator.calculateChange(amount, denominations);
    }

    public Map<Denomination, Integer> getDenominations() {
        return Map.copyOf(denominations);
    }
}