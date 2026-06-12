package com.example.pos.menu.dto;

import com.example.pos.menu.MenuItem;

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
    public static MenuItemResponse from(MenuItem item) {
        return new MenuItemResponse(
                item.getId(),
                item.getName(),
                item.getCategory(),
                item.getPriceCents(),
                item.isAvailable(),
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }
}
