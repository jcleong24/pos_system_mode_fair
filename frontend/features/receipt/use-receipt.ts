"use client";

import { useEffect, useState } from "react";
import { api } from "@/lib/api";
import type { Receipt } from "@/lib/types";

export function useReceipt(receiptNumber: string) {
  const [receipt, setReceipt] = useState<Receipt | null>(null);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!receiptNumber) return;
    api.receipt(receiptNumber)
      .then(setReceipt)
      .catch((loadError: Error) => setError(loadError.message));
  }, [receiptNumber]);

  return { receipt, error };
}
