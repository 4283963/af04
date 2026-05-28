import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { ShelfLocation } from '../models/shelf-location.model';
import { ApiResponse } from '../models/stock-movement.model';

@Injectable({
  providedIn: 'root'
})
export class ShelfLocationService {
  private apiUrl = 'http://localhost:8080/api/locations';

  constructor(private http: HttpClient) {}

  getAllLocations(): Observable<ShelfLocation[]> {
    return this.http.get<ApiResponse<ShelfLocation[]>>(this.apiUrl)
      .pipe(map(response => response.data));
  }

  getAvailableLocations(): Observable<ShelfLocation[]> {
    return this.http.get<ApiResponse<ShelfLocation[]>>(`${this.apiUrl}/available`)
      .pipe(map(response => response.data));
  }
}
