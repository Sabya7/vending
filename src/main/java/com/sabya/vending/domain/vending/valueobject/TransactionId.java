package com.sabya.vending.domain.vending.valueobject;

import lombok.Value;

import java.util.UUID;

@Value
public class TransactionId {
    UUID value;

    private TransactionId(UUID value) {
        if (value == null) {
            throw new IllegalArgumentException("TransactionId cannot be null");
        }
        this.value = value;
    }

    public static TransactionId generate() {
        return new TransactionId(UUID.randomUUID());
    }

    public static TransactionId of(UUID uuid) {
        return new TransactionId(uuid);
    }
}
