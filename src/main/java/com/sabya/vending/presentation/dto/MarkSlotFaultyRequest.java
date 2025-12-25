package com.sabya.vending.presentation.dto;

import jakarta.validation.constraints.NotBlank;

public record MarkSlotFaultyRequest(
        @NotBlank(message = "Reason cannot be blank")
        String reason
) {
}

