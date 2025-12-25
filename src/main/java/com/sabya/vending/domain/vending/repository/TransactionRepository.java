package com.sabya.vending.domain.vending.repository;

import com.sabya.vending.domain.vending.aggregate.Transaction;
import com.sabya.vending.domain.vending.aggregate.TransactionStatus;
import com.sabya.vending.domain.vending.valueobject.TransactionId;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository {
    Optional<Transaction> findById(TransactionId id);

    Transaction save(Transaction transaction);

    void delete(TransactionId id);

    List<Transaction> findByStatus(TransactionStatus status);

    List<Transaction> findPendingTransactionsOlderThan(Instant threshold);
}