import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { StockMovement, StockMovementRequest, ApiResponse } from '../models/stock-movement.model';

@Injectable({
  providedIn: 'root'
})
export class StockMovementService {
  private apiUrl = 'http://localhost:8080/api/movements';

  constructor(private http: HttpClient) {}

  createMovement(request: StockMovementRequest): Observable<StockMovement> {
    return this.http.post<ApiResponse<StockMovement>>(this.apiUrl, request)
      .pipe(map(response => response.data));
  }

  startMovement(id: number): Observable<StockMovement> {
    return this.http.put<ApiResponse<StockMovement>>(`${this.apiUrl}/${id}/start`, {})
      .pipe(map(response => response.data));
  }

  completeMovement(id: number): Observable<StockMovement> {
    return this.http.put<ApiResponse<StockMovement>>(`${this.apiUrl}/${id}/complete`, {})
      .pipe(map(response => response.data));
  }

  getAllMovements(): Observable<StockMovement[]> {
    return this.http.get<ApiResponse<StockMovement[]>>(this.apiUrl)
      .pipe(map(response => response.data));
  }

  getPendingMovements(): Observable<StockMovement[]> {
    return this.http.get<ApiResponse<StockMovement[]>>(`${this.apiUrl}/pending`)
      .pipe(map(response => response.data));
  }

  getInProgressMovements(): Observable<StockMovement[]> {
    return this.http.get<ApiResponse<StockMovement[]>>(`${this.apiUrl}/in-progress`)
      .pipe(map(response => response.data));
  }
}
