package com.example.pos.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CheckoutRequest(
        @NotEmpty List<@Valid CheckoutItemRequest> items,
        @Min(0) int cashReceivedCents
) {
    public record CheckoutItemRequest(
            @NotNull Long menuItemId,
            @Min(1) int quantity
    ) {}
}
