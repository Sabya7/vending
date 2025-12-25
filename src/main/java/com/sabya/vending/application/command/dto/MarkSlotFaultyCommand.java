package com.sabya.vending.application.command.dto;

import com.sabya.vending.domain.vending.valueobject.SlotId;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MarkSlotFaultyCommand(
        @NotNull(message = "Slot ID cannot be null")
        SlotId slotId,
        
        @NotBlank(message = "Reason cannot be blank")
        String reason
) {
}

