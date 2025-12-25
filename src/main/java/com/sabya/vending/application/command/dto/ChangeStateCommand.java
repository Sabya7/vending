package com.sabya.vending.application.command.dto;

import com.sabya.vending.domain.vending.aggregate.VendingMachineState;
import jakarta.validation.constraints.NotNull;

public record ChangeStateCommand(
        @NotNull(message = "New state cannot be null")
        VendingMachineState newState,
        
        String reason
) {
}

