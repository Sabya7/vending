package com.sabya.vending.infrastructure.persistence.repository;

import com.sabya.vending.domain.cash.aggregate.CashInventory;
import com.sabya.vending.domain.cash.repository.CashInventoryRepository;
import com.sabya.vending.infrastructure.persistence.entity.CashInventoryEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CashInventoryRepositoryAdapter implements CashInventoryRepository {

    private final JpaCashInventoryRepository jpaRepository;

    @Override
    public Optional<CashInventory> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(this::toDomain);
    }

    @Override
    public CashInventory save(CashInventory cashInventory) {
        try {
            CashInventoryEntity entity = toEntity(cashInventory);
            CashInventoryEntity saved = jpaRepository.save(entity);
            return toDomain(saved);
        } catch (OptimisticLockingFailureException e) {
            throw new OptimisticLockingFailureException(
                    "Cash inventory was modified by another transaction", e);
        }
    }

    @Override
    public void delete(UUID id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public Optional<CashInventory> findCashInventory() {
        UUID defaultId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        return findById(defaultId);
    }

    private CashInventoryEntity toEntity(CashInventory aggregate) {
        return CashInventoryEntity.builder()
                .id(aggregate.getId())
                .denominations(new HashMap<>(aggregate.getDenominations()))
                .version(aggregate.getVersion())
                .build();
    }

    private CashInventory toDomain(CashInventoryEntity entity) {
        return CashInventory.of(
                entity.getId(),
                entity.getDenominations(),
                entity.getVersion()
        );
    }
}