package com.sabya.vending.application.command.handler;

import com.sabya.vending.application.command.dto.SelectProductCommand;
import com.sabya.vending.domain.inventory.aggregate.SlotInventory;
import com.sabya.vending.domain.inventory.aggregate.Product;
import com.sabya.vending.domain.inventory.repository.ProductRepository;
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
public class SelectProductCommandHandler {
    
    private final TransactionRepository transactionRepository;
    private final SlotInventoryRepository slotInventoryRepository;
    private final ProductRepository productRepository;
    
    @Transactional
    public void handle(SelectProductCommand command) {
        log.debug("Handling SelectProductCommand for transaction: {}, slot: {}", 
                command.transactionId(), command.slotId());
        
        Transaction transaction = transactionRepository.findById(command.transactionId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Transaction not found: " + command.transactionId()));
        
        SlotInventory slotInventory = slotInventoryRepository.findBySlotId(command.slotId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Slot not found: " + command.slotId()));
        
        if (!slotInventory.isAvailable()) {
            throw new IllegalStateException(
                    "Product not available in slot: " + command.slotId() + 
                    " (status: " + slotInventory.getStatus() + ")");
        }
        
        Product product = productRepository.findById(slotInventory.getProductId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Product not found: " + slotInventory.getProductId()));
        
        Transaction updatedTransaction = transaction.selectProduct(
                slotInventory.getProductId(),
                command.slotId(),
                product.getPrice()
        );
        
        transactionRepository.save(updatedTransaction);
        
        log.info("Product selected: {} from slot: {} for transaction: {}", 
                product.getName(), command.slotId(), command.transactionId());
    }
}

