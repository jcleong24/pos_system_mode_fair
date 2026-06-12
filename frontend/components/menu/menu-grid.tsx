import { Plus } from "lucide-react";
import type { MenuItem } from "@/lib/types";
import { formatMoney } from "@/lib/utils";
import { Badge } from "@/components/ui/badge";

export function MenuGrid({ items, onAddItem }: { items: MenuItem[]; onAddItem: (item: MenuItem) => void }) {
  if (!items.length) {
    return <div className="rounded-lg border border-dashed p-10 text-center text-muted-foreground">No available items in this category.</div>;
  }

  return (
    <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
      {items.map((item) => (
        <button
          key={item.id}
          type="button"
          onClick={() => onAddItem(item)}
          className="group rounded-lg border bg-white p-5 text-left shadow-soft transition hover:-translate-y-0.5 hover:border-primary/50"
        >
          <div className="mb-8 flex items-start justify-between gap-3">
            <Badge>{item.category}</Badge>
            <Plus className="h-5 w-5 text-muted-foreground group-hover:text-primary" />
          </div>
          <h2 className="font-semibold">{item.name}</h2>
          <p className="mt-1 text-lg font-bold text-primary">{formatMoney(item.priceCents)}</p>
        </button>
      ))}
    </div>
  );
}
