export type MovementStatus = 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';

export interface StockMovement {
  id: number;
  inventoryId: number;
  sku: string;
  fromLocationId?: number;
  fromLocationCode?: string;
  toLocationId: number;
  toLocationCode: string;
  quantity: number;
  status: MovementStatus;
  operatorName?: string;
  remark?: string;
  createdAt: Date;
  updatedAt: Date;
}

export interface StockMovementRequest {
  inventoryId: number;
  fromLocationId?: number;
  toLocationId: number;
  quantity: number;
  operatorName?: string;
  remark?: string;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}
