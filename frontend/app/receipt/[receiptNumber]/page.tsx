import { ReceiptView } from "@/components/receipt/receipt-view";

export default async function ReceiptPage({
  params,
}: {
  params: Promise<{ receiptNumber: string }>;
}) {
  const { receiptNumber } = await params;
  return <ReceiptView receiptNumber={decodeURIComponent(receiptNumber)} />;
}
