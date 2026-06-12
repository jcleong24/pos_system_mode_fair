export type MenuItem = {
  id: number;
  name: string;
  category: string;
  priceCents: number;
  isAvailable: boolean;
  createdAt: string;
  updatedAt: string;
};

export type CartItem = MenuItem & { quantity: number };

export type MenuItemInput = {
  name: string;
  category: string;
  priceCents: number;
  isAvailable: boolean;
};

export type Receipt = {
  receiptNumber: string;
  orderNumber: string;
  createdAt: string;
  items: Array<{ itemName: string; quantity: number; unitPriceCents: number; lineTotalCents: number }>;
  subtotalCents: number;
  totalCents: number;
  cashReceivedCents: number;
  changeCents: number;
  paymentStatus: string;
};
