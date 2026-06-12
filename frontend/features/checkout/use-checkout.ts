"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { api } from "@/lib/api";
import type { CartItem } from "@/lib/types";

export function useCheckout() {
  const router = useRouter();
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [error, setError] = useState("");

  async function submitCheckout(items: CartItem[], cashReceivedCents: number) {
    setError("");
    setIsSubmitting(true);
    try {
      const receipt = await api.checkout(
        items.map((item) => ({ menuItemId: item.id, quantity: item.quantity })),
        cashReceivedCents
      );
      router.push(`/receipt/${encodeURIComponent(receipt.receiptNumber)}`);
      return true;
    } catch (checkoutError) {
      setError(checkoutError instanceof Error ? checkoutError.message : "Checkout failed");
      return false;
    } finally {
      setIsSubmitting(false);
    }
  }

  return { submitCheckout, isSubmitting, error, setError };
}
