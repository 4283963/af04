import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { InventoryService } from './services/inventory.service';
import { ShelfLocationService } from './services/shelf-location.service';
import { StockMovementService } from './services/stock-movement.service';
import { WebSocketService } from './services/websocket.service';
import { HotItemService } from './services/hot-item.service';
import { Inventory } from './models/inventory.model';
import { ShelfLocation } from './models/shelf-location.model';
import { StockMovement, StockMovementRequest, MovementStatus } from './models/stock-movement.model';
import { HotItemSuggestion } from './models/hot-item-suggestion.model';
import { Subscription, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="container">
      <div class="header">
        <h1>🚗 汽配城仓库管理系统</h1>
        <p style="margin-top: 8px; opacity: 0.9;">动态货位调配 · 实时进度监控</p>
        <div *ngIf="!wsConnected" style="margin-top: 12px; padding: 8px 16px; background: rgba(255,193,7,0.2); border-radius: 4px; font-size: 14px;">
          ⚠️ WebSocket 连接中... 实时功能将在连接成功后启用
        </div>
      </div>

      <div class="card hot-item-card" *ngIf="hotSuggestions.length > 0 || isAnalyzing">
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;">
          <h2 class="card-title" style="margin-bottom: 0;">🔥 热销商品优化建议</h2>
          <button class="btn btn-primary" (click)="analyzeHotItems()" [disabled]="isAnalyzing">
            {{ isAnalyzing ? '分析中...' : '一键优化' }}
          </button>
        </div>
        <div *ngIf="isAnalyzing" style="text-align: center; padding: 20px; color: #6b7280;">
          正在分析最近一个月的出库数据...
        </div>
        <table class="table" *ngIf="hotSuggestions.length > 0 && !isAnalyzing">
          <thead>
            <tr>
              <th>SKU</th>
              <th>名称</th>
              <th>出库次数</th>
              <th>当前货位</th>
              <th>建议货位</th>
              <th>原因</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let suggestion of hotSuggestions" class="hot-item-row">
              <td><strong>{{ suggestion.sku }}</strong></td>
              <td>{{ suggestion.name }}</td>
              <td><span class="badge badge-hot">{{ suggestion.outboundCount }} 次</span></td>
              <td>{{ suggestion.currentLocationCode }}</td>
              <td><strong class="suggested-location">{{ suggestion.suggestedLocationCode }}</strong></td>
              <td style="font-size: 12px; color: #6b7280;">{{ suggestion.reason }}</td>
              <td>
                <button class="btn btn-success btn-sm" (click)="createMovementFromSuggestion(suggestion)">
                  创建转移
                </button>
              </td>
            </tr>
          </tbody>
        </table>
        <div *ngIf="hotSuggestions.length === 0 && !isAnalyzing" style="text-align: center; padding: 20px; color: #6b7280;">
          暂无需要优化的热销商品
        </div>
      </div>

      <div class="row">
        <div class="col">
          <div class="card">
            <h2 class="card-title">📦 货位转移</h2>
            <form (ngSubmit)="submitMovement()">
              <div class="form-group">
                <label>选择配件</label>
                <select class="form-control" [(ngModel)]="formData.inventoryId" name="inventoryId" required>
                  <option [ngValue]="null">请选择配件</option>
                  <option *ngFor="let item of inventoryList" [ngValue]="item.id">
                    {{ item.sku }} - {{ item.name }} (当前: {{ item.shelfLocationCode || '待上架' }})
                  </option>
                </select>
              </div>

              <div class="form-group">
                <label>目标货位</label>
                <select class="form-control" [(ngModel)]="formData.toLocationId" name="toLocationId" required>
                  <option [ngValue]="null">请选择目标货位</option>
                  <option *ngFor="let loc of availableLocations" [ngValue]="loc.id">
                    {{ loc.code }} (容量: {{ loc.currentCapacity }}/{{ loc.maxCapacity }})
                  </option>
                </select>
              </div>

              <div class="form-group">
                <label>转移数量</label>
                <input type="number" class="form-control" [(ngModel)]="formData.quantity" name="quantity" min="1" required>
              </div>

              <div class="form-group">
                <label>操作员</label>
                <input type="text" class="form-control" [(ngModel)]="formData.operatorName" name="operatorName">
              </div>

              <div class="form-group">
                <label>备注</label>
                <input type="text" class="form-control" [(ngModel)]="formData.remark" name="remark">
              </div>

              <button type="submit" class="btn btn-primary" [disabled]="isSubmitting">
                {{ isSubmitting ? '提交中...' : '提交转移' }}
              </button>
              <span *ngIf="submitError" style="color: #ef4444; margin-left: 12px; font-size: 14px;">
                {{ submitError }}
              </span>
            </form>
          </div>

          <div class="card">
            <h2 class="card-title">🔄 进行中的转移</h2>
            <div *ngIf="activeMovements.length === 0" style="color: #9ca3af; text-align: center; padding: 20px;">
              暂无进行中的转移
            </div>
            <table class="table" *ngIf="activeMovements.length > 0">
              <thead>
                <tr>
                  <th>SKU</th>
                  <th>从货位</th>
                  <th>到货位</th>
                  <th>数量</th>
                  <th>状态</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr *ngFor="let movement of activeMovements">
                  <td>{{ movement.sku }}</td>
                  <td>{{ movement.fromLocationCode || '待入库' }}</td>
                  <td>{{ movement.toLocationCode }}</td>
                  <td>{{ movement.quantity }}</td>
                  <td>
                    <span [ngClass]="'badge badge-' + getStatusClass(movement.status)">
                      {{ getStatusText(movement.status) }}
                    </span>
                  </td>
                  <td>
                    <button *ngIf="movement.status === 'PENDING'" 
                            class="btn btn-success btn-sm" 
                            (click)="startMovement(movement.id)">
                      开始
                    </button>
                    <button *ngIf="movement.status === 'IN_PROGRESS'" 
                            class="btn btn-success btn-sm" 
                            (click)="completeMovement(movement.id)">
                      完成
                    </button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <div class="col">
          <div class="card">
            <h2 class="card-title">🗺️ 货位拓扑图</h2>
            <div style="margin-bottom: 12px;">
              <label style="margin-right: 12px;">
                <input type="radio" name="zone" value="A" [(ngModel)]="selectedZone" (change)="filterLocations()"> A区
              </label>
              <label style="margin-right: 12px;">
                <input type="radio" name="zone" value="B" [(ngModel)]="selectedZone" (change)="filterLocations()"> B区
              </label>
              <label style="margin-right: 12px;">
                <input type="radio" name="zone" value="C" [(ngModel)]="selectedZone" (change)="filterLocations()"> C区
              </label>
              <label>
                <input type="radio" name="zone" value="D" [(ngModel)]="selectedZone" (change)="filterLocations()"> D区
              </label>
            </div>
            <div class="shelf-grid">
              <div *ngFor="let loc of filteredLocations" 
                   class="shelf-cell" 
                   [ngClass]="loc.isOccupied ? 'occupied' : 'empty'">
                <div class="code">{{ loc.code }}</div>
                <div class="capacity">{{ loc.currentCapacity }}/{{ loc.maxCapacity }}</div>
                <div *ngIf="loc.category" style="font-size: 10px; color: #3b82f6; margin-top: 4px;">
                  {{ loc.category }}
                </div>
              </div>
            </div>
          </div>

          <div class="card">
            <h2 class="card-title">📋 库存列表</h2>
            <table class="table">
              <thead>
                <tr>
                  <th>SKU</th>
                  <th>名称</th>
                  <th>数量</th>
                  <th>货位</th>
                  <th>标签</th>
                </tr>
              </thead>
              <tbody>
                <tr *ngFor="let item of inventoryList" [class.hot-item]="isHotItem(item.id)">
                  <td>{{ item.sku }}</td>
                  <td>{{ item.name }}</td>
                  <td>{{ item.quantity }}</td>
                  <td>
                    <span [style.color]="item.shelfLocationCode ? '#2563eb' : '#9ca3af'">
                      {{ item.shelfLocationCode || '待上架' }}
                    </span>
                  </td>
                  <td>
                    <span *ngIf="isHotItem(item.id)" class="badge badge-hot">🔥 热销</span>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  `
})
export class AppComponent implements OnInit, OnDestroy {
  inventoryList: Inventory[] = [];
  allLocations: ShelfLocation[] = [];
  availableLocations: ShelfLocation[] = [];
  filteredLocations: ShelfLocation[] = [];
  activeMovements: StockMovement[] = [];
  hotSuggestions: HotItemSuggestion[] = [];
  hotItemIds: Set<number> = new Set();
  
  selectedZone = 'A';
  isSubmitting = false;
  isAnalyzing = false;
  submitError: string | null = null;
  wsConnected = false;
  dataLoaded = false;
  
  formData: StockMovementRequest = {
    inventoryId: 0,
    toLocationId: 0,
    quantity: 1,
    operatorName: '',
    remark: ''
  };

  private subscriptions: Subscription[] = [];

  constructor(
    private inventoryService: InventoryService,
    private shelfLocationService: ShelfLocationService,
    private stockMovementService: StockMovementService,
    private webSocketService: WebSocketService,
    private hotItemService: HotItemService
  ) {}

  ngOnInit() {
    this.loadInitialData();
    this.connectWebSocket();
  }

  ngOnDestroy() {
    this.subscriptions.forEach(s => s.unsubscribe());
    this.webSocketService.disconnect();
  }

  private loadInitialData() {
    this.inventoryService.getAllInventory()
      .pipe(catchError(this.handleError))
      .subscribe({
        next: (data) => {
          this.inventoryList = data || [];
          this.dataLoaded = true;
        },
        error: () => {
          this.inventoryList = [];
          this.dataLoaded = true;
        }
      });

    this.shelfLocationService.getAllLocations()
      .pipe(catchError(this.handleError))
      .subscribe({
        next: (data) => {
          this.allLocations = data || [];
          this.filterLocations();
          this.updateAvailableLocations();
        },
        error: () => {
          this.allLocations = [];
          this.filteredLocations = [];
          this.availableLocations = [];
        }
      });

    this.stockMovementService.getAllMovements()
      .pipe(catchError(this.handleError))
      .subscribe({
        next: (data) => {
          this.activeMovements = (data || []).filter(m => 
            m.status !== 'COMPLETED' && m.status !== 'CANCELLED'
          );
        },
        error: () => {
          this.activeMovements = [];
        }
      });
  }

  private connectWebSocket() {
    this.webSocketService.connect();

    this.webSocketService.connectionStatus$().subscribe(connected => {
      this.wsConnected = connected;
    });

    this.subscriptions.push(
      this.webSocketService.movement$.subscribe({
        next: (movement) => {
          this.updateMovementList(movement);
          if (movement.status === 'COMPLETED') {
            this.refreshInventoryData();
          }
        },
        error: (err) => {
          console.error('WebSocket movement error:', err);
        }
      })
    );

    this.subscriptions.push(
      this.webSocketService.location$.subscribe({
        next: (locations) => {
          this.allLocations = locations || [];
          this.filterLocations();
          this.updateAvailableLocations();
        },
        error: (err) => {
          console.error('WebSocket location error:', err);
        }
      })
    );
  }

  private updateMovementList(movement: StockMovement) {
    if (!movement) return;
    
    const index = this.activeMovements.findIndex(m => m?.id === movement.id);
    if (index >= 0) {
      if (movement.status === 'COMPLETED' || movement.status === 'CANCELLED') {
        this.activeMovements.splice(index, 1);
      } else {
        this.activeMovements[index] = movement;
      }
    } else if (movement.status !== 'COMPLETED' && movement.status !== 'CANCELLED') {
      this.activeMovements = [movement, ...this.activeMovements];
    }
  }

  private refreshInventoryData() {
    this.inventoryService.getAllInventory()
      .pipe(catchError(this.handleError))
      .subscribe({
        next: (data) => {
          this.inventoryList = data || [];
        },
        error: () => {
          // Silently handle error, data will be refreshed on next poll
        }
      });
  }

  private updateAvailableLocations() {
    this.availableLocations = (this.allLocations || []).filter(l => 
      l.currentCapacity < l.maxCapacity
    );
  }

  filterLocations() {
    this.filteredLocations = (this.allLocations || [])
      .filter(loc => loc.zone === this.selectedZone)
      .sort((a, b) => {
        if (a.rowNum !== b.rowNum) return a.rowNum - b.rowNum;
        if (a.colNum !== b.colNum) return a.colNum - b.colNum;
        return a.level - b.level;
      });
  }

  submitMovement() {
    if (!this.formData.inventoryId || !this.formData.toLocationId || !this.formData.quantity) {
      this.submitError = '请填写必填字段';
      return;
    }

    const selectedItem = this.inventoryList.find(i => i?.id === this.formData.inventoryId);
    if (selectedItem?.shelfLocationId) {
      this.formData.fromLocationId = selectedItem.shelfLocationId;
    }

    this.isSubmitting = true;
    this.submitError = null;
    
    this.stockMovementService.createMovement(this.formData)
      .pipe(catchError(this.handleError))
      .subscribe({
        next: () => {
          this.isSubmitting = false;
          this.resetForm();
        },
        error: (err) => {
          this.isSubmitting = false;
          this.submitError = err?.message || '提交失败，请重试';
        }
      });
  }

  startMovement(id: number) {
    if (!id) return;
    
    this.stockMovementService.startMovement(id)
      .pipe(catchError(this.handleError))
      .subscribe({
        error: (err) => {
          console.error('Start movement error:', err);
        }
      });
  }

  completeMovement(id: number) {
    if (!id) return;
    
    this.stockMovementService.completeMovement(id)
      .pipe(catchError(this.handleError))
      .subscribe({
        error: (err) => {
          console.error('Complete movement error:', err);
        }
      });
  }

  private resetForm() {
    this.formData = {
      inventoryId: 0,
      toLocationId: 0,
      quantity: 1,
      operatorName: '',
      remark: ''
    };
    this.submitError = null;
  }

  private handleError(error: any) {
    console.error('API Error:', error);
    const errorMessage = error?.message || '操作失败';
    return throwError(() => new Error(errorMessage));
  }

  getStatusClass(status: MovementStatus): string {
    switch (status) {
      case 'PENDING': return 'pending';
      case 'IN_PROGRESS': return 'in-progress';
      case 'COMPLETED': return 'completed';
      default: return 'pending';
    }
  }

  getStatusText(status: MovementStatus): string {
    switch (status) {
      case 'PENDING': return '待处理';
      case 'IN_PROGRESS': return '进行中';
      case 'COMPLETED': return '已完成';
      case 'CANCELLED': return '已取消';
      default: return status;
    }
  }

  analyzeHotItems() {
    this.isAnalyzing = true;
    this.hotSuggestions = [];
    
    this.hotItemService.getHotItemSuggestions()
      .pipe(catchError(this.handleError))
      .subscribe({
        next: (suggestions) => {
          this.hotSuggestions = suggestions || [];
          this.hotItemIds = new Set(this.hotSuggestions.map(s => s.inventoryId));
          this.isAnalyzing = false;
        },
        error: () => {
          this.isAnalyzing = false;
          this.hotSuggestions = [];
          this.hotItemIds = new Set();
        }
      });
  }

  isHotItem(inventoryId: number): boolean {
    return this.hotItemIds.has(inventoryId);
  }

  createMovementFromSuggestion(suggestion: HotItemSuggestion) {
    const selectedItem = this.inventoryList.find(i => i?.id === suggestion.inventoryId);
    const suggestedLocation = this.allLocations.find(l => l.code === suggestion.suggestedLocationCode);
    
    if (selectedItem && suggestedLocation) {
      this.formData.inventoryId = suggestion.inventoryId;
      this.formData.toLocationId = suggestedLocation.id;
      this.formData.quantity = Math.min(selectedItem.quantity, suggestedLocation.maxCapacity - suggestedLocation.currentCapacity);
      
      if (selectedItem.shelfLocationId) {
        this.formData.fromLocationId = selectedItem.shelfLocationId;
      }
      
      this.formData.remark = '热销商品优化：' + suggestion.reason;
      
      window.scrollTo({ top: 0, behavior: 'smooth' });
    }
  }
}
