"use client";

import { FormEvent, useState } from "react";
import { Pencil, Plus, Trash2 } from "lucide-react";
import { useMenuItems } from "@/features/menu/use-menu-items";
import type { MenuItem, MenuItemInput } from "@/lib/types";
import { formatMoney, ringgitToCents } from "@/lib/utils";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";

type MenuForm = { name: string; category: string; priceRinggit: string; isAvailable: boolean };
const emptyForm: MenuForm = { name: "", category: "", priceRinggit: "", isAvailable: true };

export function MenuManager() {
  const menu = useMenuItems();
  const [isDialogOpen, setIsDialogOpen] = useState(false);
  const [editingItem, setEditingItem] = useState<MenuItem | null>(null);
  const [form, setForm] = useState<MenuForm>(emptyForm);
  const [isSaving, setIsSaving] = useState(false);

  function openForm(item?: MenuItem) {
    setEditingItem(item ?? null);
    setForm(item ? {
      name: item.name,
      category: item.category,
      priceRinggit: (item.priceCents / 100).toFixed(2),
      isAvailable: item.isAvailable,
    } : emptyForm);
    menu.setError("");
    setIsDialogOpen(true);
  }

  async function handleSave(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const input: MenuItemInput = {
      name: form.name.trim(),
      category: form.category.trim(),
      priceCents: ringgitToCents(form.priceRinggit),
      isAvailable: form.isAvailable,
    };

    setIsSaving(true);
    menu.setError("");
    try {
      await menu.saveItem(input, editingItem?.id);
      setIsDialogOpen(false);
    } catch (saveError) {
      menu.setError(saveError instanceof Error ? saveError.message : "Unable to save menu item");
    } finally {
      setIsSaving(false);
    }
  }

  async function handleDelete(item: MenuItem) {
    if (!window.confirm(`Delete ${item.name}? Existing receipts will keep their item snapshot.`)) return;
    menu.setError("");
    try {
      await menu.deleteItem(item.id);
    } catch (deleteError) {
      menu.setError(deleteError instanceof Error ? deleteError.message : "Unable to delete menu item");
    }
  }

  return (
    <main className="mx-auto max-w-6xl p-4 sm:p-6">
      <div className="mb-6 flex items-end justify-between gap-4">
        <div>
          <p className="text-sm font-semibold uppercase tracking-widest text-primary">Catalogue</p>
          <h1 className="mt-1 text-3xl font-bold">Menu management</h1>
        </div>
        <Button onClick={() => openForm()}><Plus className="h-4 w-4" /> Add item</Button>
      </div>

      {menu.error && <p className="mb-4 rounded-md bg-red-50 p-3 text-sm text-red-700">{menu.error}</p>}
      <Card>
        <CardContent className="overflow-x-auto p-0">
          <table className="w-full min-w-[680px] text-left text-sm">
            <thead className="border-b bg-muted/50 text-xs uppercase tracking-wide text-muted-foreground">
              <tr><th className="p-4">Item</th><th className="p-4">Category</th><th className="p-4">Price</th><th className="p-4">Status</th><th className="p-4 text-right">Actions</th></tr>
            </thead>
            <tbody>
              {menu.items.map((item) => (
                <tr key={item.id} className="border-b last:border-0">
                  <td className="p-4 font-medium">{item.name}</td>
                  <td className="p-4">{item.category}</td>
                  <td className="p-4 font-semibold">{formatMoney(item.priceCents)}</td>
                  <td className="p-4">
                    <Badge className={item.isAvailable ? "" : "bg-slate-200 text-slate-600"}>
                      {item.isAvailable ? "Available" : "Unavailable"}
                    </Badge>
                  </td>
                  <td className="p-4">
                    <div className="flex justify-end gap-1">
                      <Button variant="ghost" size="icon" onClick={() => openForm(item)} aria-label={`Edit ${item.name}`}><Pencil className="h-4 w-4" /></Button>
                      <Button variant="ghost" size="icon" onClick={() => void handleDelete(item)} aria-label={`Delete ${item.name}`}><Trash2 className="h-4 w-4 text-destructive" /></Button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          {menu.isLoading && <p className="p-8 text-center text-muted-foreground">Loading menu...</p>}
          {!menu.isLoading && !menu.items.length && <p className="p-8 text-center text-muted-foreground">No menu items yet.</p>}
        </CardContent>
      </Card>

      <Dialog open={isDialogOpen} onOpenChange={setIsDialogOpen}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>{editingItem ? "Edit menu item" : "New menu item"}</DialogTitle>
            <DialogDescription>Enter prices in ringgit. They are sent to the backend as integer cents.</DialogDescription>
          </DialogHeader>
          <form className="space-y-4" onSubmit={handleSave}>
            <div className="space-y-2">
              <Label htmlFor="menu-name">Name</Label>
              <Input id="menu-name" required maxLength={120} value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} />
            </div>
            <div className="space-y-2">
              <Label htmlFor="menu-category">Category</Label>
              <Input id="menu-category" required maxLength={80} value={form.category} onChange={(event) => setForm({ ...form, category: event.target.value })} />
            </div>
            <div className="space-y-2">
              <Label htmlFor="menu-price">Price (RM)</Label>
              <Input id="menu-price" required type="number" min="0" step="0.01" value={form.priceRinggit} onChange={(event) => setForm({ ...form, priceRinggit: event.target.value })} />
            </div>
            <label className="flex items-center gap-3 rounded-md border p-3 text-sm font-medium">
              <input type="checkbox" className="h-4 w-4 accent-emerald-700" checked={form.isAvailable} onChange={(event) => setForm({ ...form, isAvailable: event.target.checked })} />
              Available for ordering
            </label>
            {menu.error && <p className="text-sm text-destructive">{menu.error}</p>}
            <Button className="w-full" type="submit" disabled={isSaving}>{isSaving ? "Saving..." : "Save item"}</Button>
          </form>
        </DialogContent>
      </Dialog>
    </main>
  );
}
