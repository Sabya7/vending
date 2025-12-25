package com.sabya.vending.application.command.handler;

import com.sabya.vending.application.command.dto.CreateTransactionCommand;
import com.sabya.vending.domain.vending.aggregate.Transaction;
import com.sabya.vending.domain.vending.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class CreateTransactionCommandHandler {
    
    private final TransactionRepository transactionRepository;
    
    @Transactional
    public Transaction handle(CreateTransactionCommand command) {
        log.debug("Handling CreateTransactionCommand for transaction: {}", command.transactionId());
        
        Transaction transaction = Transaction.create(command.transactionId());
        
        Transaction saved = transactionRepository.save(transaction);
        
        log.info("Transaction created: {}", command.transactionId());
        
        return saved;
    }
}

