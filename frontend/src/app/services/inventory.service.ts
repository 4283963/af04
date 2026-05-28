import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { Inventory } from '../models/inventory.model';
import { ApiResponse } from '../models/stock-movement.model';

@Injectable({
  providedIn: 'root'
})
export class InventoryService {
  private apiUrl = 'http://localhost:8080/api/inventory';

  constructor(private http: HttpClient) {}

  getAllInventory(): Observable<Inventory[]> {
    return this.http.get<ApiResponse<Inventory[]>>(this.apiUrl)
      .pipe(map(response => response.data));
  }

  getInventoryById(id: number): Observable<Inventory> {
    return this.http.get<ApiResponse<Inventory>>(`${this.apiUrl}/${id}`)
      .pipe(map(response => response.data));
  }
}
