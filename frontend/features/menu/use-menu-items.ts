"use client";

import { useCallback, useEffect, useState } from "react";
import { api } from "@/lib/api";
import type { MenuItem, MenuItemInput } from "@/lib/types";

export function useMenuItems() {
  const [items, setItems] = useState<MenuItem[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState("");

  const loadItems = useCallback(async () => {
    setError("");
    try {
      setItems(await api.menu());
    } catch (loadError) {
      setError(loadError instanceof Error ? loadError.message : "Unable to load menu items");
    } finally {
      setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadItems();
  }, [loadItems]);

  async function saveItem(input: MenuItemInput, menuItemId?: number) {
    if (menuItemId) await api.updateMenuItem(menuItemId, input);
    else await api.createMenuItem(input);
    await loadItems();
  }

  async function deleteItem(menuItemId: number) {
    await api.deleteMenuItem(menuItemId);
    await loadItems();
  }

  return { items, isLoading, error, setError, saveItem, deleteItem };
}
