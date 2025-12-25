package com.sabya.vending.application.command.dto;

import com.sabya.vending.domain.vending.valueobject.TransactionId;
import jakarta.validation.constraints.NotNull;

public record CancelTransactionCommand(
    @NotNull(message = "Transaction ID is required")
    TransactionId transactionId
) {
}

