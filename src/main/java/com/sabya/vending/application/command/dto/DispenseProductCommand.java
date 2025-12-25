package com.sabya.vending.application.command.dto;

import com.sabya.vending.domain.vending.valueobject.SlotId;
import com.sabya.vending.domain.vending.valueobject.TransactionId;
import jakarta.validation.constraints.NotNull;


public record DispenseProductCommand(
    @NotNull(message = "Transaction ID is required")
    TransactionId transactionId,
    
    @NotNull(message = "Slot ID is required")
    SlotId slotId
) {
}

