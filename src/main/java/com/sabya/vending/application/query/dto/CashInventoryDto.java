package com.sabya.vending.application.query.dto;

import com.sabya.vending.domain.vending.valueobject.Denomination;
import com.sabya.vending.domain.vending.valueobject.Money;

import java.util.Map;

public record CashInventoryDto(
        Map<Denomination, Integer> denominations,
        Money totalValue
) {
}

