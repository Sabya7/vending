package com.sabya.vending.application.query.dto;

import com.sabya.vending.domain.vending.aggregate.TransactionStatus;
import com.sabya.vending.domain.vending.valueobject.Money;
import com.sabya.vending.domain.vending.valueobject.ProductId;
import com.sabya.vending.domain.vending.valueobject.SlotId;
import com.sabya.vending.domain.vending.valueobject.TransactionId;

import java.time.Instant;
import java.util.List;

public record TransactionHistoryDto(
        List<TransactionItemDto> transactions,
        int totalCount,
        int pageNumber,
        int pageSize,
        boolean hasMore
) {
    public record TransactionItemDto(
            TransactionId id,
            Money amountInserted,
            Money amountRequired,
            Money changeAmount,
            ProductId productId,
            SlotId slotId,
            TransactionStatus status,
            String failureReason,
            Instant createdAt,
            Instant updatedAt
    ) {
    }
}

