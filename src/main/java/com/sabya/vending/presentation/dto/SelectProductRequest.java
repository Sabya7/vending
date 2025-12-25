package com.sabya.vending.presentation.dto;

import jakarta.validation.constraints.NotBlank;

public record SelectProductRequest(
        @NotBlank(message = "Slot ID cannot be blank")
        String slotId
) {
}

