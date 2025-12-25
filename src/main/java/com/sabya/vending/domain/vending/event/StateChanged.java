package com.sabya.vending.domain.vending.event;

import lombok.Getter;

@Getter
public class StateChanged extends DomainEvent {
    private final String oldState;
    private final String newState;
    private final String entityId;

    public StateChanged(String aggregateId, String oldState, String newState, String entityId) {
        super(aggregateId);
        this.oldState = oldState;
        this.newState = newState;
        this.entityId = entityId;
    }
}
