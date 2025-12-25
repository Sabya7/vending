package com.sabya.vending.application.command.handler;

import com.sabya.vending.application.command.dto.AddCashCommand;
import com.sabya.vending.domain.cash.aggregate.CashInventory;
import com.sabya.vending.domain.cash.repository.CashInventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;


@Component
@RequiredArgsConstructor
@Slf4j
public class AddCashCommandHandler {
    
    private final CashInventoryRepository cashInventoryRepository;
    
    private static final UUID DEFAULT_CASH_INVENTORY_ID = 
            UUID.fromString("00000000-0000-0000-0000-000000000001");
    
    @Transactional
    public void handle(AddCashCommand command) {
        log.debug("Handling AddCashCommand: {} x {}", 
                command.quantity(), command.denomination());
        
        CashInventory cashInventory = cashInventoryRepository.findCashInventory()
                .orElseGet(() -> {
                    log.info("Cash inventory not found, creating new one");
                    return CashInventory.create(DEFAULT_CASH_INVENTORY_ID);
                });
        
        CashInventory updatedInventory = cashInventory.addCash(
                command.denomination(), 
                command.quantity()
        );
        
        cashInventoryRepository.save(updatedInventory);
        
        log.info("Cash added: {} x {} (total quantity: {})", 
                command.quantity(), 
                command.denomination(),
                updatedInventory.getQuantity(command.denomination()));
    }
}

