package com.sabya.vending.application.service;

import com.sabya.vending.application.command.dto.CancelTransactionCommand;
import com.sabya.vending.application.command.handler.CancelTransactionCommandHandler;
import com.sabya.vending.domain.vending.aggregate.Transaction;
import com.sabya.vending.domain.vending.aggregate.TransactionStatus;
import com.sabya.vending.domain.vending.repository.TransactionRepository;
import com.sabya.vending.infrastructure.config.VendingMachineProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;


@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionTimeoutService {
    
    private final TransactionRepository transactionRepository;
    private final CancelTransactionCommandHandler cancelTransactionCommandHandler;
    private final VendingMachineProperties properties;

    @Scheduled(fixedDelayString = "${vending.machine.timeout-check-interval-seconds:30}000")
    @Transactional
    public void checkAndCancelTimedOutTransactions() {
        log.debug("Checking for timed-out transactions");
        
        Instant threshold = Instant.now().minusSeconds(properties.getTransactionTimeoutSeconds());
        List<Transaction> timedOutTransactions = transactionRepository.findPendingTransactionsOlderThan(threshold);
        
        if (timedOutTransactions.isEmpty()) {
            log.debug("No timed-out transactions found");
            return;
        }
        
        log.info("Found {} timed-out transaction(s) to cancel", timedOutTransactions.size());
        
        for (Transaction transaction : timedOutTransactions) {
            try {
                if (canCancel(transaction)) {
                    cancelTransactionCommandHandler.handle(
                            new CancelTransactionCommand(transaction.getId()));
                    log.info("Cancelled timed-out transaction: {} (age: {} seconds)", 
                            transaction.getId(),
                            Instant.now().getEpochSecond() - transaction.getCreatedAt().getEpochSecond());
                } else {
                    log.warn("Cannot cancel timed-out transaction: {} - Status: {}", 
                            transaction.getId(), transaction.getStatus());
                }
            } catch (Exception e) {
                log.error("Failed to cancel timed-out transaction: {}", transaction.getId(), e);
            }
        }
    }
    
    private boolean canCancel(Transaction transaction) {
        TransactionStatus status = transaction.getStatus();
        return status == TransactionStatus.PENDING
                || status == TransactionStatus.MONEY_INSERTED
                || status == TransactionStatus.PRODUCT_SELECTED
                || status == TransactionStatus.VALIDATING;
    }
}

