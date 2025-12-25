package com.sabya.vending.domain.vending.aggregate;

public enum TransactionStatus {
    PENDING,
    MONEY_INSERTED,
    PRODUCT_SELECTED,
    VALIDATING,
    DISPENSING,
    RETURNING_CHANGE,
    COMPLETED,
    FAILED,
    CANCELLED
}
