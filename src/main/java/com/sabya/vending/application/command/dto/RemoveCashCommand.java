package com.sabya.vending.application.command.dto;

import com.sabya.vending.domain.vending.valueobject.Denomination;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;


public record RemoveCashCommand(
    @NotNull(message = "Denomination is required")
    Denomination denomination,
    
    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be positive")
    Integer quantity
) {
}

