"use client";

import Link from "next/link";
import { CheckCircle2, Printer } from "lucide-react";
import { useReceipt } from "@/features/receipt/use-receipt";
import { formatMoney } from "@/lib/utils";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";

export function ReceiptView({ receiptNumber }: { receiptNumber: string }) {
  const { receipt, error } = useReceipt(receiptNumber);

  if (error) {
    return <main className="mx-auto max-w-xl p-6"><p className="rounded-md bg-red-50 p-4 text-red-700">{error}</p></main>;
  }
  if (!receipt) {
    return <main className="mx-auto max-w-xl p-6 text-muted-foreground">Loading receipt...</main>;
  }

  return (
    <main className="mx-auto max-w-xl p-4 sm:p-6">
      <div className="no-print mb-5 flex items-center justify-between gap-3">
        <Button variant="outline" asChild><Link href="/">New order</Link></Button>
        <Button variant="outline" onClick={() => window.print()}><Printer className="h-4 w-4" /> Print</Button>
      </div>
      <Card>
        <CardContent className="p-6 sm:p-8">
          <div className="mb-7 text-center">
            <CheckCircle2 className="mx-auto mb-3 h-12 w-12 text-primary" />
            <h1 className="text-2xl font-bold">Payment complete</h1>
            <Badge className="mt-3">{receipt.paymentStatus}</Badge>
          </div>
          <div className="grid grid-cols-2 gap-3 border-y py-4 text-sm">
            <span className="text-muted-foreground">Receipt</span><span className="text-right font-medium">{receipt.receiptNumber}</span>
            <span className="text-muted-foreground">Order</span><span className="text-right font-medium">{receipt.orderNumber}</span>
            <span className="text-muted-foreground">Date</span><span className="text-right font-medium">{new Date(receipt.createdAt).toLocaleString("en-MY")}</span>
          </div>
          <div className="space-y-4 py-5">
            {receipt.items.map((item, index) => (
              <div key={`${item.itemName}-${index}`} className="flex justify-between gap-4 text-sm">
                <div><p className="font-medium">{item.itemName}</p><p className="text-muted-foreground">{item.quantity} x {formatMoney(item.unitPriceCents)}</p></div>
                <span className="font-semibold">{formatMoney(item.lineTotalCents)}</span>
              </div>
            ))}
          </div>
          <div className="space-y-3 border-t pt-5">
            <div className="flex justify-between"><span>Total</span><span className="text-xl font-bold">{formatMoney(receipt.totalCents)}</span></div>
            <div className="flex justify-between text-sm"><span className="text-muted-foreground">Cash received</span><span>{formatMoney(receipt.cashReceivedCents)}</span></div>
            <div className="flex justify-between rounded-lg bg-secondary p-3 font-semibold"><span>Change</span><span>{formatMoney(receipt.changeCents)}</span></div>
          </div>
        </CardContent>
      </Card>
    </main>
  );
}
