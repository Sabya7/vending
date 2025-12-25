package com.sabya.vending.application.command.dto;

import com.sabya.vending.domain.vending.valueobject.SlotId;
import jakarta.validation.constraints.NotNull;

public record ResetFaultCommand(
        @NotNull(message = "Slot ID cannot be null")
        SlotId slotId
) {
}

