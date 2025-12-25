package com.sabya.vending.application.command.handler;

import com.sabya.vending.application.command.dto.InsertMoneyCommand;
import com.sabya.vending.domain.cash.aggregate.CashInventory;
import com.sabya.vending.domain.cash.repository.CashInventoryRepository;
import com.sabya.vending.domain.vending.aggregate.Transaction;
import com.sabya.vending.domain.vending.repository.TransactionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class InsertMoneyCommandHandler {
    
    private static final UUID DEFAULT_CASH_INVENTORY_ID = 
            UUID.fromString("00000000-0000-0000-0000-000000000001");
    
    private final TransactionRepository transactionRepository;
    private final CashInventoryRepository cashInventoryRepository;
    
    @Transactional
    public void handle(InsertMoneyCommand command) {
        log.debug("Handling InsertMoneyCommand for transaction: {}", command.transactionId());
        
        Transaction transaction = transactionRepository.findById(command.transactionId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Transaction not found: " + command.transactionId()));
        
        Transaction updatedTransaction = transaction.insertMoney(command.amount());
        transactionRepository.save(updatedTransaction);
        
        CashInventory cashInventory = cashInventoryRepository.findCashInventory()
                .orElseGet(() -> CashInventory.create(DEFAULT_CASH_INVENTORY_ID));
        
        CashInventory updatedCash = cashInventory.addCash(
                command.denomination(),
                1
        );
        cashInventoryRepository.save(updatedCash);
        
        log.info("Money inserted: {} ({}) into transaction: {}", 
                command.amount(), command.denomination(), command.transactionId());
    }
}
