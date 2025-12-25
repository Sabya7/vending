package com.sabya.vending.infrastructure.event;

import com.sabya.vending.domain.vending.event.DomainEvent;

public interface DomainEventPublisher {
    

    void publish(DomainEvent event);
}

