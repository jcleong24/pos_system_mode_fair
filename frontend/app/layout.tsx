import type { Metadata } from "next";
import Link from "next/link";
import { ClipboardList, UtensilsCrossed } from "lucide-react";
import "./globals.css";

export const metadata: Metadata = {
  title: "Kedai POS",
  description: "Simple cash POS for food and beverage businesses",
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="en">
      <body>
        <header className="no-print border-b bg-white">
          <div className="mx-auto flex h-16 max-w-[1500px] items-center justify-between px-4 sm:px-6">
            <Link href="/" className="flex items-center gap-2 font-bold tracking-tight">
              <span className="grid h-9 w-9 place-items-center rounded-lg bg-primary text-primary-foreground">
                <UtensilsCrossed className="h-5 w-5" />
              </span>
              Kedai POS
            </Link>
            <nav className="flex items-center gap-1 text-sm font-medium">
              <Link href="/" className="rounded-md px-3 py-2 hover:bg-muted">Take order</Link>
              <Link href="/menu" className="flex items-center gap-2 rounded-md px-3 py-2 hover:bg-muted">
                <ClipboardList className="h-4 w-4" /> Menu
              </Link>
            </nav>
          </div>
        </header>
        {children}
      </body>
    </html>
  );
}
