package com.sabya.vending.infrastructure.persistence.entity;

import com.sabya.vending.domain.vending.aggregate.TransactionStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transactions", indexes = {
    @Index(name = "idx_transaction_id", columnList = "id"),
    @Index(name = "idx_transaction_status", columnList = "status"),
    @Index(name = "idx_transaction_created", columnList = "created_at"),
    @Index(name = "idx_transaction_slot", columnList = "slot_id")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionEntity {
    
    @Id
    @Column(columnDefinition = "UUID")
    private UUID id;
    
    @Column(name = "amount_inserted_paise", nullable = false)
    private Long amountInsertedPaise;
    
    @Column(name = "amount_required_paise")
    private Long amountRequiredPaise;
    
    @Column(name = "change_amount_paise")
    private Long changeAmountPaise;
    
    @Column(name = "product_id", columnDefinition = "UUID")
    private UUID productId;
    
    @Column(name = "slot_id", length = 10)
    private String slotId;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionStatus status;
    
    @Column(name = "failure_reason", length = 500)
    private String failureReason;
    
    @Version
    private Long version;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}

