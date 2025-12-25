package com.sabya.vending.domain.vending.aggregate;

import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
public class MachineState {
    private final UUID id;
    private final VendingMachineState currentState;
    private final String previousState;
    private final String reason;
    private final long version;
    private final Instant lastStateChange;

    private MachineState(UUID id, VendingMachineState currentState, String previousState,
                         String reason, long version, Instant lastStateChange) {
        if (id == null) {
            throw new IllegalArgumentException("Machine ID cannot be null");
        }
        if (currentState == null) {
            throw new IllegalArgumentException("Current state cannot be null");
        }
        this.id = id;
        this.currentState = currentState;
        this.previousState = previousState;
        this.reason = reason;
        this.version = version;
        this.lastStateChange = lastStateChange;
    }

    public static MachineState create(UUID id) {
        Instant now = Instant.now();
        return new MachineState(id, VendingMachineState.IDLE, null, null, 0, now);
    }
    
    public static MachineState create() {
        Instant now = Instant.now();
        return new MachineState(UUID.randomUUID(), VendingMachineState.IDLE, null, null, 0, now);
    }

    public static MachineState of(UUID id, VendingMachineState currentState,
                                  String previousState, String reason, long version,
                                  Instant lastStateChange) {
        return new MachineState(id, currentState, previousState, reason, version, lastStateChange);
    }

    public MachineState transitionTo(VendingMachineState newState) {
        return transitionTo(newState, null);
    }

    public MachineState transitionTo(VendingMachineState newState, String reason) {
        if (newState == null) {
            throw new IllegalArgumentException("New state cannot be null");
        }
        if (!canTransitionTo(newState)) {
            throw new IllegalStateException(
                    "Cannot transition from " + currentState + " to " + newState);
        }

        if (newState == VendingMachineState.OUT_OF_SERVICE &&
                (reason == null || reason.isBlank())) {
            throw new IllegalArgumentException(
                    "Reason is required when transitioning to OUT_OF_SERVICE");
        }

        return new MachineState(id, newState, currentState.name(), reason,
                version + 1, Instant.now());
    }

    public boolean canTransitionTo(VendingMachineState newState) {
        if (newState == null) {
            return false;
        }

        if (currentState == newState) {
            return true;
        }

        return switch (currentState) {
            case IDLE -> newState == VendingMachineState.OUT_OF_SERVICE
                    || newState == VendingMachineState.MAINTENANCE;
            case OUT_OF_SERVICE -> newState == VendingMachineState.IDLE
                    || newState == VendingMachineState.MAINTENANCE;
            case MAINTENANCE -> newState == VendingMachineState.IDLE
                    || newState == VendingMachineState.OUT_OF_SERVICE;
        };
    }

    public boolean isIdle() {
        return currentState == VendingMachineState.IDLE;
    }

    public boolean isOutOfService() {
        return currentState == VendingMachineState.OUT_OF_SERVICE;
    }

    public boolean isInMaintenance() {
        return currentState == VendingMachineState.MAINTENANCE;
    }

    public boolean canAcceptTransactions() {
        return currentState == VendingMachineState.IDLE;
    }

    public String getStateChangeReason() {
        return reason;
    }
}