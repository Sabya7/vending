package com.sabya.vending.infrastructure.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sabya.vending.domain.vending.event.*;
import com.sabya.vending.infrastructure.persistence.entity.OutboxEventEntity;
import com.sabya.vending.infrastructure.persistence.repository.JpaOutboxEventRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;


@Component
@Slf4j
public class OutboxEventProcessor {
    
    private final JpaOutboxEventRepository outboxRepository;
    private final DomainEventPublisher domainEventPublisher;
    private final ObjectMapper objectMapper;
    
    public OutboxEventProcessor(JpaOutboxEventRepository outboxRepository,
                                DomainEventPublisher domainEventPublisher,
                                @Qualifier("eventObjectMapper") ObjectMapper objectMapper) {
        this.outboxRepository = outboxRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.objectMapper = objectMapper;
    }
    
    private static final int MAX_RETRIES = 3;
    private static final int BATCH_SIZE = 10;
    

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void processOutboxEvents() {
        List<OutboxEventEntity> pendingEvents = outboxRepository.findPendingEvents();
        
        if (pendingEvents.isEmpty()) {
            return;
        }
        
        log.debug("Processing {} pending events from outbox", pendingEvents.size());
        
        int processed = 0;
        for (OutboxEventEntity outboxEvent : pendingEvents) {
            if (processed >= BATCH_SIZE) {
                break;
            }
            
            try {
                outboxRepository.markAsProcessing(outboxEvent.getId());
                
                DomainEvent event = deserializeEvent(outboxEvent);
                domainEventPublisher.publish(event);
                
                outboxRepository.markAsPublished(outboxEvent.getId(), Instant.now());
                
                log.info("Published event from outbox: {} (aggregate: {})", 
                        outboxEvent.getEventType(), outboxEvent.getAggregateId());
                
                processed++;
                
            } catch (Exception e) {
                log.error("Failed to publish event from outbox: {} (retry: {})", 
                        outboxEvent.getId(), outboxEvent.getRetryCount(), e);
                
                if (outboxEvent.getRetryCount() >= MAX_RETRIES) {
                    outboxRepository.markAsFailed(outboxEvent.getId(), 
                            e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName());
                    log.error("Event {} exceeded max retries, marking as FAILED", outboxEvent.getId());
                } else {
                    outboxRepository.resetToPending(outboxEvent.getId());
                    log.debug("Event {} reset to PENDING for retry (attempt: {})", 
                            outboxEvent.getId(), outboxEvent.getRetryCount() + 1);
                }
            }
        }
    }

    private DomainEvent deserializeEvent(OutboxEventEntity outboxEvent) throws Exception {
        String eventType = outboxEvent.getEventType();
        String eventData = outboxEvent.getEventData();
        
        Class<? extends DomainEvent> eventClass = getEventClass(eventType);
        
        if (eventClass == null) {
            throw new IllegalArgumentException("Unknown event type: " + eventType);
        }
        
        return objectMapper.readValue(eventData, eventClass);
    }
    
    private Class<? extends DomainEvent> getEventClass(String eventType) {
        return switch (eventType) {
            case "MoneyInserted" -> MoneyInserted.class;
            case "ProductSelected" -> ProductSelected.class;
            case "TransactionCompleted" -> TransactionCompleted.class;
            case "ProductDispensed" -> ProductDispensed.class;
            case "ChangeReturned" -> ChangeReturned.class;
            case "InventoryLow" -> InventoryLow.class;
            case "SlotFaulty" -> SlotFaulty.class;
            case "StateChanged" -> StateChanged.class;
            default -> null;
        };
    }
}

