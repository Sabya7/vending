package com.sabya.vending.application.command.handler;

import com.sabya.vending.application.command.dto.MarkSlotFaultyCommand;
import com.sabya.vending.domain.inventory.aggregate.SlotInventory;
import com.sabya.vending.domain.inventory.repository.SlotInventoryRepository;
import com.sabya.vending.domain.vending.event.SlotFaulty;
import com.sabya.vending.infrastructure.event.OutboxEventPublisher;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class MarkSlotFaultyCommandHandler {
    
    private final SlotInventoryRepository slotInventoryRepository;
    private final OutboxEventPublisher outboxEventPublisher;
    
    @Transactional
    public void handle(MarkSlotFaultyCommand command) {
        log.debug("Handling MarkSlotFaultyCommand for slot: {}", command.slotId());
        
        SlotInventory slotInventory = slotInventoryRepository.findBySlotId(command.slotId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Slot not found: " + command.slotId()));
        
        SlotInventory faultySlot = slotInventory.markFaulty(command.reason());
        slotInventoryRepository.save(faultySlot);
        
        SlotFaulty event = new SlotFaulty(
                slotInventory.getSlotId().getValue(),
                command.slotId(),
                command.reason()
        );
        outboxEventPublisher.saveToOutbox(event);
        
        log.info("Slot marked as faulty: {} - Reason: {}", command.slotId(), command.reason());
    }
}

