export interface ShelfLocation {
  id: number;
  code: string;
  zone: string;
  rowNum: number;
  colNum: number;
  level: number;
  maxCapacity: number;
  currentCapacity: number;
  isOccupied: boolean;
  category?: string;
}
