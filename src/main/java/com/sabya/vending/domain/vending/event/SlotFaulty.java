package com.sabya.vending.domain.vending.event;

import com.sabya.vending.domain.vending.valueobject.SlotId;
import lombok.Getter;

@Getter
public class SlotFaulty extends DomainEvent {
    private final SlotId slotId;
    private final String reason;

    public SlotFaulty(String aggregateId, SlotId slotId, String reason) {
        super(aggregateId);
        this.slotId = slotId;
        this.reason = reason;
    }
}
