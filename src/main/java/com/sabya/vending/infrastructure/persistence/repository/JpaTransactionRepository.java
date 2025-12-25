package com.sabya.vending.infrastructure.persistence.repository;

import com.sabya.vending.domain.vending.aggregate.TransactionStatus;
import com.sabya.vending.infrastructure.persistence.entity.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface JpaTransactionRepository extends JpaRepository<TransactionEntity, UUID> {

    List<TransactionEntity> findByStatus(TransactionStatus status);

    @Query("SELECT t FROM TransactionEntity t WHERE t.status IN :statuses AND t.createdAt < :threshold")
    List<TransactionEntity> findPendingTransactionsOlderThan(
            @Param("statuses") List<TransactionStatus> statuses,
            @Param("threshold") Instant threshold
    );
}
