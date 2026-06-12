"use client";

import { useMemo, useState } from "react";
import { CartPanel } from "@/components/cart/cart-panel";
import { MenuGrid } from "@/components/menu/menu-grid";
import { Button } from "@/components/ui/button";
import { useCart } from "@/features/cart/use-cart";
import { useCheckout } from "@/features/checkout/use-checkout";
import { useMenuItems } from "@/features/menu/use-menu-items";
import { ringgitToCents } from "@/lib/utils";

export function PosScreen() {
  const menu = useMenuItems();
  const cart = useCart();
  const checkout = useCheckout();
  const [selectedCategory, setSelectedCategory] = useState("All");
  const [cashReceived, setCashReceived] = useState("");

  const categories = useMemo(
    () => ["All", ...Array.from(new Set(menu.items.map((item) => item.category)))],
    [menu.items]
  );
  const availableItems = menu.items.filter(
    (item) => item.isAvailable && (selectedCategory === "All" || item.category === selectedCategory)
  );
  const cashReceivedCents = ringgitToCents(cashReceived);

  async function handleCheckout() {
    const completed = await checkout.submitCheckout(cart.items, cashReceivedCents);
    if (completed) {
      cart.clearCart();
      setCashReceived("");
    }
  }

  return (
    <main className="mx-auto grid max-w-[1500px] gap-6 p-4 sm:p-6 lg:grid-cols-[1fr_400px]">
      <section>
        <div className="mb-5">
          <p className="text-sm font-semibold uppercase tracking-widest text-primary">New order</p>
          <h1 className="mt-1 text-3xl font-bold tracking-tight">What are we serving?</h1>
        </div>
        <div className="mb-5 flex flex-wrap gap-2">
          {categories.map((category) => (
            <Button
              key={category}
              size="sm"
              variant={selectedCategory === category ? "default" : "outline"}
              onClick={() => setSelectedCategory(category)}
            >
              {category}
            </Button>
          ))}
        </div>
        {menu.error && <p className="mb-4 rounded-md bg-red-50 p-3 text-sm text-red-700">{menu.error}</p>}
        {menu.isLoading ? <p className="text-muted-foreground">Loading menu...</p> : <MenuGrid items={availableItems} onAddItem={cart.addItem} />}
      </section>
      <aside>
        <CartPanel
          items={cart.items}
          totalCents={cart.totalCents}
          cashReceived={cashReceived}
          cashReceivedCents={cashReceivedCents}
          isSubmitting={checkout.isSubmitting}
          error={checkout.error}
          onCashChange={(value) => { setCashReceived(value); checkout.setError(""); }}
          onQuantityChange={cart.updateQuantity}
          onRemoveItem={cart.removeItem}
          onCheckout={() => void handleCheckout()}
        />
      </aside>
    </main>
  );
}
