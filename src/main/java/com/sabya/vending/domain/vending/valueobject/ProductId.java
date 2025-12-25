package com.sabya.vending.domain.vending.valueobject;

import lombok.Value;

import java.util.UUID;

@Value
public class ProductId {
    UUID value;

    private ProductId(UUID value) {
        this.value = value;
    }

    public static ProductId generate() { return new ProductId(UUID.randomUUID()); }
    public static ProductId of(UUID uuid) { return new ProductId(uuid); }
}
