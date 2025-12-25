package com.sabya.vending.application.command.handler;

import com.sabya.vending.application.command.dto.CancelTransactionCommand;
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
public class CancelTransactionCommandHandler {
    
    private final TransactionRepository transactionRepository;
    
    @Transactional
    public void handle(CancelTransactionCommand command) {
        log.debug("Handling CancelTransactionCommand for transaction: {}", command.transactionId());
        
        Transaction transaction = transactionRepository.findById(command.transactionId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Transaction not found: " + command.transactionId()));
        
        Transaction cancelled = transaction.cancel();
        
        transactionRepository.save(cancelled);
        
        log.info("Transaction cancelled: {}", command.transactionId());
    }
}

