package com.sabya.vending.application.command.handler;

import com.sabya.vending.application.command.dto.ResetFaultCommand;
import com.sabya.vending.domain.inventory.aggregate.SlotInventory;
import com.sabya.vending.domain.inventory.aggregate.SlotStatus;
import com.sabya.vending.domain.inventory.repository.SlotInventoryRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class ResetFaultCommandHandler {
    
    private final SlotInventoryRepository slotInventoryRepository;
    
    @Transactional
    public void handle(ResetFaultCommand command) {
        log.debug("Handling ResetFaultCommand for slot: {}", command.slotId());
        
        SlotInventory slotInventory = slotInventoryRepository.findBySlotId(command.slotId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Slot not found: " + command.slotId()));
        
        if (slotInventory.getStatus() == SlotStatus.FAULTY) {
            SlotInventory activeSlot = slotInventory.markActive();
            slotInventoryRepository.save(activeSlot);
            
            log.info("Slot fault reset: {} - Slot is now active", command.slotId());
        } else {
            log.warn("Attempted to reset fault for slot that is not faulty: {} - Current status: {}", 
                    command.slotId(), slotInventory.getStatus());
            throw new IllegalStateException(
                    "Slot is not faulty. Current status: " + slotInventory.getStatus());
        }
    }
}

