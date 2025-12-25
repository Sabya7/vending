package com.sabya.vending.domain.vending.repository;

import com.sabya.vending.domain.vending.aggregate.MachineState;

import java.util.Optional;
import java.util.UUID;

public interface MachineStateRepository {
    Optional<MachineState> findById(UUID id);
    
    MachineState save(MachineState machineState);
    
    void delete(UUID id);
    
    default Optional<MachineState> findMachineState() {
        return Optional.empty();
    }
}