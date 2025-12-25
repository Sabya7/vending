package com.sabya.vending.application.command.dto;

import com.sabya.vending.domain.vending.valueobject.Denomination;
import com.sabya.vending.domain.vending.valueobject.Money;
import com.sabya.vending.domain.vending.valueobject.TransactionId;
import jakarta.validation.constraints.NotNull;


public record InsertMoneyCommand(
    @NotNull(message = "Transaction ID is required")
    TransactionId transactionId,
    
    @NotNull(message = "Amount is required")
    Money amount,
    
    @NotNull(message = "Denomination is required")
    Denomination denomination
) {
}