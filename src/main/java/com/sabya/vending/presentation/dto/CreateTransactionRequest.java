package com.sabya.vending.presentation.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateTransactionRequest(
        @NotNull(message = "Denomination cannot be null")
        String denomination,
        
        @Positive(message = "Quantity must be positive")
        int quantity
) {
}

