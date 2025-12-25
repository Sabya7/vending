package com.sabya.vending.application.query;

import com.sabya.vending.domain.vending.aggregate.TransactionStatus;

import java.util.Optional;

public record GetTransactionHistoryQuery(
        int pageNumber,
        int pageSize,
        Optional<TransactionStatus> statusFilter
) {
    public GetTransactionHistoryQuery {
        if (pageNumber < 0) {
            throw new IllegalArgumentException("Page number must be non-negative");
        }
        if (pageSize <= 0 || pageSize > 100) {
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }
    }
    
    public static GetTransactionHistoryQuery of(int pageNumber, int pageSize) {
        return new GetTransactionHistoryQuery(pageNumber, pageSize, Optional.empty());
    }
    
    public static GetTransactionHistoryQuery withStatus(int pageNumber, int pageSize, TransactionStatus status) {
        return new GetTransactionHistoryQuery(pageNumber, pageSize, Optional.of(status));
    }
}

