package com.sabya.vending.infrastructure.persistence.entity;

import com.sabya.vending.domain.vending.aggregate.VendingMachineState;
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
@Table(name = "machine_state", indexes = {
    @Index(name = "idx_machine_id", columnList = "id")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MachineStateEntity {
    
    @Id
    @Column(columnDefinition = "UUID")
    private UUID id;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "current_state", nullable = false, length = 20)
    private VendingMachineState currentState;
    
    @Column(name = "previous_state", length = 20)
    private String previousState;
    
    @Column(length = 500)
    private String reason;
    
    @Version
    private Long version;
    
    @CreatedDate
    @Column(name = "last_state_change", nullable = false, updatable = false)
    private Instant lastStateChange;
    
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}

