import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map, catchError } from 'rxjs/operators';
import { HotItemSuggestion } from '../models/hot-item-suggestion.model';
import { ApiResponse } from '../models/stock-movement.model';

@Injectable({
  providedIn: 'root'
})
export class HotItemService {
  private apiUrl = 'http://localhost:8080/api/hot-items';

  constructor(private http: HttpClient) {}

  getHotItemSuggestions(): Observable<HotItemSuggestion[]> {
    return this.http.get<ApiResponse<HotItemSuggestion[]>>(`${this.apiUrl}/suggestions`)
      .pipe(
        map(response => response.data || []),
        catchError(error => {
          console.error('获取爆款建议失败:', error);
          return [];
        })
      );
  }
}
