package com.sabya.vending.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UpdatePriceRequest(
        @NotNull(message = "Price in paise is required")
        @Positive(message = "Price must be positive")
        Long priceInPaise
) {
}

