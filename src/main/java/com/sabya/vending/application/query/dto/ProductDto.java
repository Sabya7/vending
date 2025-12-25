package com.sabya.vending.application.query.dto;

import com.sabya.vending.domain.vending.valueobject.Money;
import com.sabya.vending.domain.vending.valueobject.ProductId;

public record ProductDto(
        ProductId id,
        String name,
        Money price
) {
}

