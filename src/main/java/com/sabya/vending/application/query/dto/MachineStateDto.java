package com.sabya.vending.application.query.dto;

import com.sabya.vending.domain.vending.aggregate.VendingMachineState;

import java.time.Instant;

public record MachineStateDto(
        VendingMachineState currentState,
        String previousState,
        String reason,
        Instant lastStateChange
) {
}

