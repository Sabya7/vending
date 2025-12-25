package com.sabya.vending.infrastructure.event;

import com.sabya.vending.domain.vending.event.DomainEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
@Slf4j
public class InMemoryDomainEventPublisher implements DomainEventPublisher {
    
    private final List<DomainEventSubscriber> subscribers = new CopyOnWriteArrayList<>();
    
    @Override
    public void publish(DomainEvent event) {
        log.info("Publishing domain event: {} for aggregate: {}", 
                event.getEventType(), event.getAggregateId());
        
        for (DomainEventSubscriber subscriber : subscribers) {
            try {
                if (subscriber.canHandle(event)) {
                    subscriber.handle(event);
                }
            } catch (Exception e) {
                log.error("Error handling event {} by subscriber {}", 
                        event.getEventType(), subscriber.getClass().getSimpleName(), e);
            }
        }
    }
    

    public void subscribe(DomainEventSubscriber subscriber) {
        subscribers.add(subscriber);
        log.debug("Registered event subscriber: {}", subscriber.getClass().getSimpleName());
    }

    public interface DomainEventSubscriber {

        boolean canHandle(DomainEvent event);
        

        void handle(DomainEvent event);
    }
}

