package com.sabya.vending.application.command.handler;

import com.sabya.vending.application.command.dto.DispenseProductCommand;
import com.sabya.vending.domain.inventory.aggregate.SlotInventory;
import com.sabya.vending.domain.inventory.repository.SlotInventoryRepository;
import com.sabya.vending.domain.vending.aggregate.Transaction;
import com.sabya.vending.domain.vending.repository.TransactionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class DispenseProductCommandHandler {
    
    private final TransactionRepository transactionRepository;
    private final SlotInventoryRepository slotInventoryRepository;
    
    @Transactional
    public void handle(DispenseProductCommand command) {
        log.debug("Handling DispenseProductCommand for transaction: {}, slot: {}", 
                command.transactionId(), command.slotId());
        
        Transaction transaction = transactionRepository.findById(command.transactionId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Transaction not found: " + command.transactionId()));
        
        if (transaction.getStatus() != com.sabya.vending.domain.vending.aggregate.TransactionStatus.DISPENSING) {
            throw new IllegalStateException(
                    "Transaction must be in DISPENSING state, but is in: " + transaction.getStatus());
        }
        
        SlotInventory slotInventory = slotInventoryRepository.findBySlotId(command.slotId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Slot not found: " + command.slotId()));
        
        if (!slotInventory.isAvailable()) {
            throw new IllegalStateException("Product not available in slot: " + command.slotId());
        }
        
        SlotInventory updatedSlot = slotInventory.decrementQuantity(1);
        slotInventoryRepository.save(updatedSlot);
        
        log.info("Product dispensed from slot: {} for transaction: {}", 
                command.slotId(), command.transactionId());
    }
}

