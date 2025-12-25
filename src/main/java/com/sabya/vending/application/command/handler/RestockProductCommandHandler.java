package com.sabya.vending.application.command.handler;

import com.sabya.vending.application.command.dto.RestockProductCommand;
import com.sabya.vending.domain.inventory.aggregate.SlotInventory;
import com.sabya.vending.domain.inventory.repository.SlotInventoryRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class RestockProductCommandHandler {
    
    private final SlotInventoryRepository slotInventoryRepository;
    
    @Transactional
    public void handle(RestockProductCommand command) {
        log.debug("Handling RestockProductCommand for slot: {}, quantity: {}", 
                command.slotId(), command.quantity());
        
        SlotInventory slotInventory = slotInventoryRepository.findBySlotId(command.slotId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Slot not found: " + command.slotId()));
        
        if (!slotInventory.getProductId().equals(command.productId())) {
            throw new IllegalArgumentException(
                    "Product ID mismatch: slot contains " + slotInventory.getProductId() + 
                    ", but command specifies " + command.productId());
        }
        
        SlotInventory updatedSlot = slotInventory.incrementQuantity(command.quantity());
        
        slotInventoryRepository.save(updatedSlot);
        
        log.info("Product restocked: {} units added to slot: {} (total: {})", 
                command.quantity(), command.slotId(), updatedSlot.getAvailableQuantity());
    }
}

