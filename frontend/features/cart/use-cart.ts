"use client";

import { useMemo, useState } from "react";
import type { CartItem, MenuItem } from "@/lib/types";

export function useCart() {
  const [items, setItems] = useState<CartItem[]>([]);

  const totalCents = useMemo(
    () => items.reduce((total, item) => total + item.priceCents * item.quantity, 0),
    [items]
  );

  function addItem(menuItem: MenuItem) {
    setItems((currentItems) => {
      const existingItem = currentItems.find((item) => item.id === menuItem.id);
      if (!existingItem) return [...currentItems, { ...menuItem, quantity: 1 }];
      return currentItems.map((item) =>
        item.id === menuItem.id ? { ...item, quantity: item.quantity + 1 } : item
      );
    });
  }

  function updateQuantity(menuItemId: number, quantityChange: number) {
    setItems((currentItems) =>
      currentItems
        .map((item) =>
          item.id === menuItemId
            ? { ...item, quantity: item.quantity + quantityChange }
            : item
        )
        .filter((item) => item.quantity > 0)
    );
  }

  function removeItem(menuItemId: number) {
    setItems((currentItems) => currentItems.filter((item) => item.id !== menuItemId));
  }

  function clearCart() {
    setItems([]);
  }

  return { items, totalCents, addItem, updateQuantity, removeItem, clearCart };
}
