package com.sabya.vending.infrastructure.persistence.repository;

import com.sabya.vending.infrastructure.persistence.entity.MachineStateEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface JpaMachineStateRepository extends JpaRepository<MachineStateEntity, UUID> {
}