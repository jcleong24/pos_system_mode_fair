import type { MenuItem, Receipt } from "@/lib/types";

async function request<T>(url: string, init?: RequestInit): Promise<T> {
  const response = await fetch(url, {
    ...init,
    headers: { "Content-Type": "application/json", ...init?.headers },
    cache: "no-store",
  });
  if (!response.ok) {
    const body = await response.json().catch(() => ({}));
    throw new Error(body.message ?? "Something went wrong");
  }
  if (response.status === 204) return undefined as T;
  return response.json();
}

export const api = {
  menu: () => request<MenuItem[]>("/api/menu-items"),
  createMenuItem: (item: Omit<MenuItem, "id" | "createdAt" | "updatedAt">) =>
    request<MenuItem>("/api/menu-items", { method: "POST", body: JSON.stringify(item) }),
  updateMenuItem: (id: number, item: Omit<MenuItem, "id" | "createdAt" | "updatedAt">) =>
    request<MenuItem>(`/api/menu-items/${id}`, { method: "PUT", body: JSON.stringify(item) }),
  deleteMenuItem: (id: number) => request<void>(`/api/menu-items/${id}`, { method: "DELETE" }),
  checkout: (items: Array<{ menuItemId: number; quantity: number }>, cashReceivedCents: number) =>
    request<Receipt>("/api/checkout", { method: "POST", body: JSON.stringify({ items, cashReceivedCents }) }),
  receipt: (receiptNumber: string) => request<Receipt>(`/api/receipts/${encodeURIComponent(receiptNumber)}`),
};
