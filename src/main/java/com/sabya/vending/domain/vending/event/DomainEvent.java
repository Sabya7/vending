package com.sabya.vending.domain.vending.event;

import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
public abstract class DomainEvent {
    private final UUID eventId;
    private final String aggregateId;
    private final Instant occurredAt;
    private final String eventType;

    protected DomainEvent(String aggregateId) {
        this.eventId = UUID.randomUUID();
        this.aggregateId = aggregateId;
        this.occurredAt = Instant.now();
        this.eventType = this.getClass().getSimpleName();
    }

}