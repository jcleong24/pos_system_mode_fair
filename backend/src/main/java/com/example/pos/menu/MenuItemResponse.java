package com.example.pos.menu;

import java.time.OffsetDateTime;

public record MenuItemResponse(
        Long id,
        String name,
        String category,
        int priceCents,
        boolean isAvailable,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    static MenuItemResponse from(MenuItem item) {
        return new MenuItemResponse(item.getId(), item.getName(), item.getCategory(),
                item.getPriceCents(), item.isAvailable(), item.getCreatedAt(), item.getUpdatedAt());
    }
}
