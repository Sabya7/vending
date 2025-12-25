package com.sabya.vending.infrastructure.persistence.entity;

import com.sabya.vending.domain.inventory.aggregate.SlotStatus;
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
@Table(name = "slot_inventory", indexes = {
    @Index(name = "idx_slot_id", columnList = "slot_id"),
    @Index(name = "idx_product_id", columnList = "product_id"),
    @Index(name = "idx_slot_status", columnList = "status"),
    @Index(name = "idx_slot_product", columnList = "slot_id,product_id")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SlotInventoryEntity {
    
    @Id
    @Column(name = "slot_id", length = 10)
    private String slotId;
    
    @Column(name = "product_id", columnDefinition = "UUID", nullable = false)
    private UUID productId;
    
    @Column(name = "available_quantity", nullable = false)
    private Integer availableQuantity;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SlotStatus status;
    
    @Column(name = "low_stock_threshold", nullable = false)
    private Integer lowStockThreshold;
    
    @Version
    private Long version;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}

