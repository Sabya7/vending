package com.sabya.vending.infrastructure.persistence.repository;

import com.sabya.vending.domain.vending.aggregate.Transaction;
import com.sabya.vending.domain.vending.aggregate.TransactionStatus;
import com.sabya.vending.domain.vending.event.DomainEvent;
import com.sabya.vending.domain.vending.repository.TransactionRepository;
import com.sabya.vending.domain.vending.valueobject.Money;
import com.sabya.vending.domain.vending.valueobject.ProductId;
import com.sabya.vending.domain.vending.valueobject.SlotId;
import com.sabya.vending.domain.vending.valueobject.TransactionId;
import com.sabya.vending.infrastructure.event.OutboxEventPublisher;
import com.sabya.vending.infrastructure.persistence.entity.TransactionEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class TransactionRepositoryAdapter implements TransactionRepository {

    private final JpaTransactionRepository jpaRepository;
    private final OutboxEventPublisher outboxEventPublisher;

    @Override
    public Optional<Transaction> findById(TransactionId id) {
        return jpaRepository.findById(id.getValue())
                .map(this::toDomain);
    }

    @Override
    public Transaction save(Transaction transaction) {
        try {
            TransactionEntity entity = toEntity(transaction);
            TransactionEntity saved = jpaRepository.save(entity);
            Transaction savedTransaction = toDomain(saved);
            
            for (DomainEvent event : transaction.getDomainEvents()) {
                outboxEventPublisher.saveToOutbox(event);
            }
            
            transaction.clearDomainEvents();
            
            return savedTransaction;
        } catch (OptimisticLockingFailureException e) {
            throw new OptimisticLockingFailureException(
                    "Transaction was modified by another transaction", e);
        }
    }

    @Override
    public void delete(TransactionId id) {
        jpaRepository.deleteById(id.getValue());
    }

    @Override
    public List<Transaction> findByStatus(TransactionStatus status) {
        return jpaRepository.findByStatus(status)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Transaction> findPendingTransactionsOlderThan(Instant threshold) {
        List<TransactionStatus> pendingStatuses = List.of(
                TransactionStatus.PENDING,
                TransactionStatus.MONEY_INSERTED,
                TransactionStatus.PRODUCT_SELECTED,
                TransactionStatus.VALIDATING
        );

        return jpaRepository.findPendingTransactionsOlderThan(pendingStatuses, threshold)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private TransactionEntity toEntity(Transaction aggregate) {
        return TransactionEntity.builder()
                .id(aggregate.getId().getValue())
                .amountInsertedPaise(aggregate.getAmountInserted().getAmountInPaise())
                .amountRequiredPaise(aggregate.getAmountRequired() != null
                        ? aggregate.getAmountRequired().getAmountInPaise() : null)
                .changeAmountPaise(aggregate.getChangeAmount() != null
                        ? aggregate.getChangeAmount().getAmountInPaise() : null)
                .productId(aggregate.getProductId() != null
                        ? aggregate.getProductId().getValue() : null)
                .slotId(aggregate.getSlotId() != null
                        ? aggregate.getSlotId().getValue() : null)
                .status(aggregate.getStatus())
                .failureReason(aggregate.getFailureReason())
                .version(aggregate.getVersion())
                .build();
    }

    private Transaction toDomain(TransactionEntity entity) {
        return Transaction.of(
                TransactionId.of(entity.getId()),
                Money.of(entity.getAmountInsertedPaise()),
                entity.getAmountRequiredPaise() != null
                        ? Money.of(entity.getAmountRequiredPaise()) : null,
                entity.getChangeAmountPaise() != null
                        ? Money.of(entity.getChangeAmountPaise()) : null,
                entity.getProductId() != null
                        ? ProductId.of(entity.getProductId()) : null,
                entity.getSlotId() != null
                        ? SlotId.of(entity.getSlotId()) : null,
                entity.getStatus(),
                entity.getFailureReason(),
                entity.getVersion(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
