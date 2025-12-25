package com.sabya.vending.infrastructure.persistence.entity;

import com.sabya.vending.domain.vending.valueobject.Denomination;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "cash_inventory", indexes = {
    @Index(name = "idx_cash_inventory_id", columnList = "id")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CashInventoryEntity {
    
    @Id
    @Column(columnDefinition = "UUID")
    private UUID id;
    
    @ElementCollection
    @CollectionTable(name = "cash_inventory_denominations", 
                     joinColumns = @JoinColumn(name = "cash_inventory_id"))
    @MapKeyEnumerated(EnumType.STRING)
    @MapKeyColumn(name = "denomination")
    @Column(name = "quantity")
    @Builder.Default
    private Map<Denomination, Integer> denominations = new HashMap<>();
    
    @Version
    private Long version;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
