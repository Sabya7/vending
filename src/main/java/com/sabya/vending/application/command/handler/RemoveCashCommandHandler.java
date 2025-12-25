package com.sabya.vending.application.command.handler;

import com.sabya.vending.application.command.dto.RemoveCashCommand;
import com.sabya.vending.domain.cash.aggregate.CashInventory;
import com.sabya.vending.domain.cash.repository.CashInventoryRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class RemoveCashCommandHandler {
    
    private final CashInventoryRepository cashInventoryRepository;
    
    @Transactional
    public void handle(RemoveCashCommand command) {
        log.debug("Handling RemoveCashCommand: {} x {}", 
                command.quantity(), command.denomination());
        
        CashInventory cashInventory = cashInventoryRepository.findCashInventory()
                .orElseThrow(() -> new EntityNotFoundException(
                        "Cash inventory not found. Cannot remove cash from empty inventory."));
        
        CashInventory updatedInventory = cashInventory.removeCash(
                command.denomination(), 
                command.quantity()
        );
        
        cashInventoryRepository.save(updatedInventory);
        
        log.info("Cash removed: {} x {} (remaining quantity: {})",
                command.quantity(), 
                command.denomination(),
                updatedInventory.getQuantity(command.denomination()));
    }
}

