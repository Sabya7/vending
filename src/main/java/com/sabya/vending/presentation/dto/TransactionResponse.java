package com.sabya.vending.presentation.dto;

import com.sabya.vending.domain.vending.aggregate.TransactionStatus;
import com.sabya.vending.domain.vending.valueobject.Money;
import com.sabya.vending.domain.vending.valueobject.TransactionId;

import java.time.Instant;

public record TransactionResponse(
        String id,
        Money amountInserted,
        Money amountRequired,
        Money changeAmount,
        String productId,
        String slotId,
        TransactionStatus status,
        String failureReason,
        Instant createdAt,
        Instant updatedAt
) {
}

