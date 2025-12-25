package com.sabya.vending.domain.vending.valueobject;

import lombok.Value;

@Value
public class SlotId {
    String value;

    private SlotId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("SlotId cannot be null or blank");
        }
        if (!value.matches("^[A-Z][0-9]+$")) {
            throw new IllegalArgumentException("SlotId must match format: letter followed by numbers (e.g., A1, B3)");
        }
        this.value = value;
    }

    public static SlotId of(String value) {
        return new SlotId(value);
    }
}
