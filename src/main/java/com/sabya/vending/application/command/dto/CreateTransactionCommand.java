package com.sabya.vending.application.command.dto;

import com.sabya.vending.domain.vending.valueobject.TransactionId;

public record CreateTransactionCommand(
    TransactionId transactionId
) {
    public CreateTransactionCommand {
        if (transactionId == null) {
            throw new IllegalArgumentException("Transaction ID is required");
        }
    }
}

