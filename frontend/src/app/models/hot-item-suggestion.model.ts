export interface HotItemSuggestion {
  inventoryId: number;
  sku: string;
  name: string;
  category: string;
  outboundCount: number;
  totalOutboundQuantity: number;
  currentLocationCode: string;
  suggestedLocationCode: string;
  reason: string;
}
