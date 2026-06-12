import { Minus, Plus, ShoppingCart, Trash2 } from "lucide-react";
import type { CartItem } from "@/lib/types";
import { formatMoney } from "@/lib/utils";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";

type CartPanelProps = {
  items: CartItem[];
  totalCents: number;
  cashReceived: string;
  cashReceivedCents: number;
  isSubmitting: boolean;
  error: string;
  onCashChange: (value: string) => void;
  onQuantityChange: (menuItemId: number, change: number) => void;
  onRemoveItem: (menuItemId: number) => void;
  onCheckout: () => void;
};

export function CartPanel(props: CartPanelProps) {
  const changeCents = Math.max(0, props.cashReceivedCents - props.totalCents);
  const canCheckout = props.items.length > 0 && props.cashReceivedCents >= props.totalCents;

  return (
    <Card className="lg:sticky lg:top-6">
      <CardHeader className="border-b">
        <CardTitle className="flex items-center gap-2">
          <ShoppingCart className="h-5 w-5" /> Current order
        </CardTitle>
      </CardHeader>
      <CardContent className="pt-5">
        {!props.items.length ? (
          <div className="grid min-h-40 place-items-center rounded-lg border border-dashed text-center text-sm text-muted-foreground">
            Select a menu item<br />to start an order.
          </div>
        ) : (
          <div className="space-y-4">
            {props.items.map((item) => (
              <div key={item.id} className="flex items-center gap-3">
                <div className="min-w-0 flex-1">
                  <p className="truncate font-medium">{item.name}</p>
                  <p className="text-sm text-muted-foreground">{formatMoney(item.priceCents)} each</p>
                </div>
                <div className="flex items-center rounded-md border">
                  <Button variant="ghost" size="icon" onClick={() => props.onQuantityChange(item.id, -1)} aria-label={`Decrease ${item.name}`}>
                    <Minus className="h-3.5 w-3.5" />
                  </Button>
                  <span className="w-6 text-center text-sm font-semibold">{item.quantity}</span>
                  <Button variant="ghost" size="icon" onClick={() => props.onQuantityChange(item.id, 1)} aria-label={`Increase ${item.name}`}>
                    <Plus className="h-3.5 w-3.5" />
                  </Button>
                </div>
                <Button variant="ghost" size="icon" onClick={() => props.onRemoveItem(item.id)} aria-label={`Remove ${item.name}`}>
                  <Trash2 className="h-4 w-4 text-destructive" />
                </Button>
              </div>
            ))}
          </div>
        )}

        <div className="my-5 border-t" />
        <div className="mb-5 flex items-end justify-between">
          <span className="text-muted-foreground">Total</span>
          <span className="text-3xl font-bold">{formatMoney(props.totalCents)}</span>
        </div>
        <div className="space-y-2">
          <Label htmlFor="cash-received">Cash received (RM)</Label>
          <Input
            id="cash-received"
            type="number"
            min="0"
            step="0.01"
            placeholder="0.00"
            value={props.cashReceived}
            onChange={(event) => props.onCashChange(event.target.value)}
          />
        </div>
        <div className="my-4 flex justify-between rounded-lg bg-secondary p-3 text-sm font-medium">
          <span>Change</span><span>{formatMoney(changeCents)}</span>
        </div>
        {props.error && <p className="mb-3 rounded-md bg-red-50 p-3 text-sm text-red-700">{props.error}</p>}
        <Button className="w-full" disabled={!canCheckout || props.isSubmitting} onClick={props.onCheckout}>
          {props.isSubmitting ? "Processing..." : "Pay with cash"}
        </Button>
      </CardContent>
    </Card>
  );
}
