package com.example.pos.checkout.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.List;

public record CheckoutRequest(
        @NotEmpty List<@Valid CheckoutItemRequest> items,
        @NotNull @PositiveOrZero Integer cashReceivedCents
) {
    public record CheckoutItemRequest(
            @NotNull Long menuItemId,
            @NotNull @Positive Integer quantity
    ) {}
}
