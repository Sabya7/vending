package com.sabya.vending.application.command.dto;

import com.sabya.vending.domain.vending.valueobject.ProductId;
import com.sabya.vending.domain.vending.valueobject.SlotId;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;


public record RestockProductCommand(
    @NotNull(message = "Slot ID is required")
    SlotId slotId,
    
    @NotNull(message = "Product ID is required")
    ProductId productId,
    
    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be positive")
    Integer quantity
) {
}

