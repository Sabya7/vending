package com.sabya.vending.infrastructure.persistence.repository;

import com.sabya.vending.infrastructure.persistence.entity.CashInventoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface JpaCashInventoryRepository extends JpaRepository<CashInventoryEntity, UUID> {

}
