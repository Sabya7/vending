package com.sabya.vending.domain.cash.repository;

import com.sabya.vending.domain.cash.aggregate.CashInventory;

import java.util.Optional;
import java.util.UUID;

public interface CashInventoryRepository {
    Optional<CashInventory> findById(UUID id);
    
    CashInventory save(CashInventory cashInventory);
    
    void delete(UUID id);
    
    default Optional<CashInventory> findCashInventory() {
        return Optional.empty();
    }
}