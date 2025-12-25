package com.sabya.vending.application.command.dto;

import com.sabya.vending.domain.vending.valueobject.Money;
import com.sabya.vending.domain.vending.valueobject.ProductId;
import jakarta.validation.constraints.NotNull;


public record UpdatePriceCommand(
    @NotNull(message = "Product ID is required")
    ProductId productId,
    
    @NotNull(message = "New price is required")
    Money newPrice
) {
}

