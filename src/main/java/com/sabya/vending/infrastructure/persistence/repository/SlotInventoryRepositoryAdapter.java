package com.sabya.vending.infrastructure.persistence.repository;

import com.sabya.vending.domain.inventory.aggregate.SlotInventory;
import com.sabya.vending.domain.inventory.repository.SlotInventoryRepository;
import com.sabya.vending.domain.vending.event.DomainEvent;
import com.sabya.vending.domain.vending.valueobject.ProductId;
import com.sabya.vending.domain.vending.valueobject.SlotId;
import com.sabya.vending.infrastructure.event.OutboxEventPublisher;
import com.sabya.vending.infrastructure.persistence.entity.SlotInventoryEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class SlotInventoryRepositoryAdapter implements SlotInventoryRepository {

    private final JpaSlotInventoryRepository jpaRepository;
    private final OutboxEventPublisher outboxEventPublisher;

    @Override
    @Cacheable(value = "slotInventory", key = "#slotId.value")
    public Optional<SlotInventory> findBySlotId(SlotId slotId) {
        return jpaRepository.findBySlotId(slotId.getValue())
                .map(this::toDomain);
    }

    @Override
    public List<SlotInventory> findByProductId(ProductId productId) {
        return jpaRepository.findByProductId(productId.getValue())
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "productCatalog", unless = "#result.isEmpty()")
    public List<SlotInventory> findAll() {
        return jpaRepository.findAll()
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    @CacheEvict(value = {"slotInventory", "productCatalog"}, 
                key = "#slotInventory.slotId.value",
                allEntries = true,
                beforeInvocation = false)
    public SlotInventory save(SlotInventory slotInventory) {
        try {
            SlotInventoryEntity entity = toEntity(slotInventory);
            SlotInventoryEntity saved = jpaRepository.save(entity);
            SlotInventory savedSlot = toDomain(saved);
            
            for (DomainEvent event : slotInventory.getDomainEvents()) {
                outboxEventPublisher.saveToOutbox(event);
            }
            
            slotInventory.clearDomainEvents();
            
            return savedSlot;
        } catch (OptimisticLockingFailureException e) {
            throw new OptimisticLockingFailureException(
                    "Slot inventory was modified by another transaction", e);
        }
    }

    @Override
    @CacheEvict(value = {"slotInventory", "productCatalog"}, 
                key = "#slotId.value",
                allEntries = true)
    public void delete(SlotId slotId) {
        jpaRepository.deleteById(slotId.getValue());
    }

    private SlotInventoryEntity toEntity(SlotInventory aggregate) {
        return SlotInventoryEntity.builder()
                .slotId(aggregate.getSlotId().getValue())
                .productId(aggregate.getProductId().getValue())
                .availableQuantity(aggregate.getAvailableQuantity())
                .status(aggregate.getStatus())
                .lowStockThreshold(aggregate.getLowStockThreshold())
                .version(aggregate.getVersion())
                .build();
    }

    private SlotInventory toDomain(SlotInventoryEntity entity) {
        return SlotInventory.of(
                SlotId.of(entity.getSlotId()),
                ProductId.of(entity.getProductId()),
                entity.getAvailableQuantity(),
                entity.getStatus(),
                entity.getLowStockThreshold(),
                entity.getVersion()
        );
    }
}
