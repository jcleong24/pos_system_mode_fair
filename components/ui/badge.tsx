import { cn } from "@/lib/utils";

export function Badge({ className, children }: { className?: string; children: React.ReactNode }) {
  return <span className={cn("inline-flex rounded-full bg-secondary px-2.5 py-1 text-xs font-semibold text-secondary-foreground", className)}>{children}</span>;
}
