package com.sabya.vending.infrastructure.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sabya.vending.domain.vending.event.DomainEvent;
import com.sabya.vending.infrastructure.persistence.entity.OutboxEventEntity;
import com.sabya.vending.infrastructure.persistence.repository.JpaOutboxEventRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;


@Component
@Slf4j
public class OutboxEventPublisher {
    
    private final JpaOutboxEventRepository outboxRepository;
    private final ObjectMapper objectMapper;
    
    public OutboxEventPublisher(JpaOutboxEventRepository outboxRepository,
                                @Qualifier("eventObjectMapper") ObjectMapper objectMapper) {
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }
    

    @Transactional
    public void saveToOutbox(DomainEvent event) {
        try {
            String eventData = objectMapper.writeValueAsString(event);
            
            OutboxEventEntity outboxEvent = OutboxEventEntity.builder()
                .id(UUID.randomUUID())
                .aggregateId(event.getAggregateId())
                .aggregateType(extractAggregateType(event))
                .eventType(event.getEventType())
                .eventData(eventData)
                .status(OutboxEventEntity.OutboxEventStatus.PENDING)
                .retryCount(0)
                .build();
            
            outboxRepository.save(outboxEvent);
            log.debug("Event saved to outbox: {} for aggregate: {}", 
                    event.getEventType(), event.getAggregateId());
        } catch (Exception e) {
            log.error("Failed to save event to outbox: {}", event.getEventType(), e);
            throw new RuntimeException("Failed to save event to outbox", e);
        }
    }
    

    private String extractAggregateType(DomainEvent event) {
        String eventType = event.getEventType();
        
        if (eventType.contains("Transaction")) {
            return "Transaction";
        }
        if (eventType.contains("Product") || eventType.contains("Inventory") || eventType.contains("Slot")) {
            return "SlotInventory";
        }
        if (eventType.contains("Cash")) {
            return "CashInventory";
        }
        if (eventType.contains("State") || eventType.contains("Machine")) {
            return "MachineState";
        }
        
        return "Unknown";
    }
}

