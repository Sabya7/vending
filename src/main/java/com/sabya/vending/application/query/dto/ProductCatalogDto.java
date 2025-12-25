package com.sabya.vending.application.query.dto;

import com.sabya.vending.domain.inventory.aggregate.SlotStatus;
import com.sabya.vending.domain.vending.valueobject.Money;
import com.sabya.vending.domain.vending.valueobject.ProductId;
import com.sabya.vending.domain.vending.valueobject.SlotId;

import java.util.List;

public record ProductCatalogDto(
        List<ProductCatalogItemDto> items
) {
    public record ProductCatalogItemDto(
            SlotId slotId,
            ProductId productId,
            String productName,
            Money price,
            int availableQuantity,
            SlotStatus status
    ) {
    }
}

