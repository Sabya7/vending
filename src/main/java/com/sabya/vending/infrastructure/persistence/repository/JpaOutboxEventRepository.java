package com.sabya.vending.infrastructure.persistence.repository;

import com.sabya.vending.infrastructure.persistence.entity.OutboxEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface JpaOutboxEventRepository extends JpaRepository<OutboxEventEntity, UUID> {
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM OutboxEventEntity e WHERE e.status = 'PENDING' ORDER BY e.createdAt ASC")
    List<OutboxEventEntity> findPendingEvents();
    
    @Modifying
    @Query("UPDATE OutboxEventEntity e SET e.status = :status WHERE e.id = :id")
    void updateStatus(@Param("id") UUID id, @Param("status") OutboxEventEntity.OutboxEventStatus status);
    
    @Modifying
    @Query("UPDATE OutboxEventEntity e SET e.status = 'PROCESSING' WHERE e.id = :id")
    void markAsProcessing(@Param("id") UUID id);
    
    @Modifying
    @Query("UPDATE OutboxEventEntity e SET e.status = 'PUBLISHED', e.publishedAt = :publishedAt WHERE e.id = :id")
    void markAsPublished(@Param("id") UUID id, @Param("publishedAt") Instant publishedAt);
    
    @Modifying
    @Query("UPDATE OutboxEventEntity e SET e.status = 'FAILED', e.errorMessage = :error, e.retryCount = e.retryCount + 1 WHERE e.id = :id")
    void markAsFailed(@Param("id") UUID id, @Param("error") String error);
    
    @Modifying
    @Query("UPDATE OutboxEventEntity e SET e.status = 'PENDING', e.retryCount = e.retryCount + 1 WHERE e.id = :id")
    void resetToPending(@Param("id") UUID id);
}

