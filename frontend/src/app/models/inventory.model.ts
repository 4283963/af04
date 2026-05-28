export interface Inventory {
  id: number;
  sku: string;
  name: string;
  brand: string;
  model: string;
  category: string;
  quantity: number;
  price: number;
  unit: string;
  shelfLocationId?: number;
  shelfLocationCode?: string;
}
