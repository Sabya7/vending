package com.sabya.vending.application.command.handler;

import com.sabya.vending.application.command.dto.ProcessTransactionCommand;
import com.sabya.vending.domain.cash.aggregate.CashInventory;
import com.sabya.vending.domain.cash.repository.CashInventoryRepository;
import com.sabya.vending.domain.cash.service.ChangeCalculator;
import com.sabya.vending.domain.inventory.aggregate.SlotInventory;
import com.sabya.vending.domain.inventory.repository.SlotInventoryRepository;
import com.sabya.vending.domain.vending.aggregate.Transaction;
import com.sabya.vending.domain.vending.aggregate.TransactionStatus;
import com.sabya.vending.domain.vending.event.ChangeReturned;
import com.sabya.vending.domain.vending.repository.TransactionRepository;
import com.sabya.vending.domain.vending.valueobject.Denomination;
import com.sabya.vending.domain.vending.valueobject.Money;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProcessTransactionCommandHandler {
    
    private final TransactionRepository transactionRepository;
    private final SlotInventoryRepository slotInventoryRepository;
    private final CashInventoryRepository cashInventoryRepository;
    private final ChangeCalculator changeCalculator;
    
    @Transactional
    public void handle(ProcessTransactionCommand command) {
        log.debug("Handling ProcessTransactionCommand for transaction: {}", command.transactionId());
        
        Transaction transaction = transactionRepository.findById(command.transactionId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Transaction not found: " + command.transactionId()));
        
        if (transaction.getStatus() != TransactionStatus.PRODUCT_SELECTED) {
            throw new IllegalStateException(
                    "Transaction must be in PRODUCT_SELECTED state, but is in: " + transaction.getStatus());
        }
        
        SagaContext context = new SagaContext(transaction);
        
        try {
            context.transaction = executeStep1_Validate(context.transaction);
            
            context.slotInventory = executeStep2_CheckAvailability(context.transaction);
            
            context.cashInventory = executeStep3_CheckChange(context.transaction);
            
            context.transaction = executeStep4_MarkDispensing(context.transaction);
            
            context.slotInventory = executeStep5_ReserveInventory(context.transaction, context.slotInventory);
            
            context.changeDenominations = executeStep6_ProcessChange(
                    context.transaction, context.cashInventory);
            
            context.transaction = transactionRepository.findById(context.transaction.getId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Transaction not found after change processing: " + context.transaction.getId()));
            
            context.transaction = executeStep7_Complete(context.transaction, context.changeDenominations);
            
            log.info("Transaction processed successfully: {}", command.transactionId());
            
        } catch (Exception e) {
            log.error("Failed to process transaction: {}", command.transactionId(), e);
            compensate(context, e);
            throw new RuntimeException("Transaction processing failed", e);
        }
    }
    
    private Transaction executeStep1_Validate(Transaction transaction) {
        Transaction validated = transaction.markValidating();
        transactionRepository.save(validated);
        return validated;
    }
    
    private SlotInventory executeStep2_CheckAvailability(Transaction transaction) {
        SlotInventory slotInventory = slotInventoryRepository.findBySlotId(transaction.getSlotId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Slot not found: " + transaction.getSlotId()));
        
        if (!slotInventory.isAvailable()) {
            throw new IllegalStateException("Product not available in slot: " + transaction.getSlotId());
        }
        
        return slotInventory;
    }
    
    private CashInventory executeStep3_CheckChange(Transaction transaction) {
        CashInventory cashInventory = cashInventoryRepository.findCashInventory()
                .orElseThrow(() -> new EntityNotFoundException("Cash inventory not found"));
        
        Money changeNeeded = transaction.getAmountInserted().subtract(transaction.getAmountRequired());
        
        if (changeNeeded.isGreaterThan(Money.ZERO)) {
            if (!cashInventory.canMakeChange(changeNeeded, changeCalculator)) {
                throw new IllegalStateException("Cannot make change for amount: " + changeNeeded);
            }
        }
        
        return cashInventory;
    }
    
    private Transaction executeStep4_MarkDispensing(Transaction transaction) {
        Transaction dispensing = transaction.markDispensing();
        transactionRepository.save(dispensing);
        return dispensing;
    }
    
    private SlotInventory executeStep5_ReserveInventory(Transaction transaction, SlotInventory slotInventory) {
        SlotInventory updatedSlot = slotInventory.decrementQuantity(1);
        slotInventoryRepository.save(updatedSlot);
        return updatedSlot;
    }
    
    private Map<Denomination, Integer> executeStep6_ProcessChange(
            Transaction transaction, CashInventory cashInventory) {
        
        Money changeNeeded = transaction.getAmountInserted().subtract(transaction.getAmountRequired());
        
        if (!changeNeeded.isGreaterThan(Money.ZERO)) {
            return Map.of();
        }
        
        Map<Denomination, Integer> calculatedChange = cashInventory.calculateChange(changeNeeded, changeCalculator);
        
        CashInventory updatedCash = cashInventory;
        for (Map.Entry<Denomination, Integer> entry : calculatedChange.entrySet()) {
            updatedCash = updatedCash.removeCash(entry.getKey(), entry.getValue());
        }
        cashInventoryRepository.save(updatedCash);
        
        Transaction returningChange = transaction.markReturningChange();
        returningChange.addDomainEvent(new ChangeReturned(
                returningChange.getId().getValue().toString(),
                returningChange.getId(),
                changeNeeded,
                calculatedChange
        ));
        transactionRepository.save(returningChange);
        
        return calculatedChange;
    }
    
    private Transaction executeStep7_Complete(Transaction transaction, Map<Denomination, Integer> changeDenominations) {
        Money changeAmount = changeDenominations.isEmpty() 
                ? Money.ZERO 
                : transaction.getAmountInserted().subtract(transaction.getAmountRequired());
        
        Transaction completed = transaction.complete(changeAmount);
        transactionRepository.save(completed);
        return completed;
    }
    
    private void compensate(SagaContext context, Exception error) {
        log.warn("Compensating transaction: {} due to error: {}", 
                context.transaction.getId(), error.getMessage());
        
        try {
            Transaction currentTransaction = transactionRepository.findById(context.transaction.getId())
                    .orElse(context.transaction);
            
            TransactionStatus currentStatus = currentTransaction.getStatus();
            
            if (currentStatus == TransactionStatus.COMPLETED || currentStatus == TransactionStatus.CANCELLED) {
                log.warn("Transaction already in final state: {}, skipping compensation", currentStatus);
                return;
            }
            
            if (currentStatus == TransactionStatus.DISPENSING || 
                currentStatus == TransactionStatus.RETURNING_CHANGE) {
                
                if (context.slotInventory != null) {
                    SlotInventory currentSlot = slotInventoryRepository.findBySlotId(
                            context.slotInventory.getSlotId())
                            .orElse(context.slotInventory);
                    
                    SlotInventory restored = currentSlot.incrementQuantity(1);
                    slotInventoryRepository.save(restored);
                    log.info("Compensated: Restored inventory for slot: {}", 
                            context.slotInventory.getSlotId());
                }
                
                if (context.changeDenominations != null && !context.changeDenominations.isEmpty()) {
                    CashInventory currentCash = cashInventoryRepository.findCashInventory()
                            .orElseThrow(() -> new EntityNotFoundException("Cash inventory not found"));
                    
                    CashInventory restored = currentCash;
                    for (Map.Entry<Denomination, Integer> entry : context.changeDenominations.entrySet()) {
                        restored = restored.addCash(entry.getKey(), entry.getValue());
                    }
                    cashInventoryRepository.save(restored);
                    log.info("Compensated: Restored cash change: {}", context.changeDenominations);
                }
            }
            
            Transaction failed = currentTransaction.fail("Processing failed: " + error.getMessage());
            transactionRepository.save(failed);
            log.info("Compensated: Transaction marked as FAILED: {}", context.transaction.getId());
            
        } catch (Exception compensationError) {
            log.error("Compensation failed for transaction: {}", context.transaction.getId(), compensationError);
            throw new RuntimeException("Compensation failed", compensationError);
        }
    }
    
    private static class SagaContext {
        Transaction transaction;
        SlotInventory slotInventory;
        CashInventory cashInventory;
        Map<Denomination, Integer> changeDenominations = Map.of();
        
        SagaContext(Transaction transaction) {
            this.transaction = transaction;
        }
    }
}

