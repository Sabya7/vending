package com.sabya.vending.application.command.dto;

import com.sabya.vending.domain.vending.valueobject.TransactionId;
import jakarta.validation.constraints.NotNull;

public record ProcessTransactionCommand(
    @NotNull(message = "Transaction ID is required")
    TransactionId transactionId
) {
}

