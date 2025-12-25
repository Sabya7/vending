package com.sabya.vending.application.query;

import com.sabya.vending.domain.vending.valueobject.SlotId;

public record GetProductBySlotQuery(
        SlotId slotId
) {
}

