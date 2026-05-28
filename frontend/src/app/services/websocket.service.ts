import { Injectable } from '@angular/core';
import { Client, IMessage } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { Subject, BehaviorSubject, Observable, timer } from 'rxjs';
import { StockMovement } from '../models/stock-movement.model';
import { ShelfLocation } from '../models/shelf-location.model';

@Injectable({
  providedIn: 'root'
})
export class WebSocketService {
  private client: Client | null = null;
  private movementSubject = new Subject<StockMovement>();
  private locationSubject = new Subject<ShelfLocation[]>();
  private connectionStatus = new BehaviorSubject<boolean>(false);
  private reconnectAttempts = 0;
  private maxReconnectAttempts = 10;
  private readonly wsUrl = 'http://localhost:8080/ws';

  movement$ = this.movementSubject.asObservable();
  location$ = this.locationSubject.asObservable();

  connectionStatus$(): Observable<boolean> {
    return this.connectionStatus.asObservable();
  }

  connect() {
    if (this.client?.active) {
      return;
    }

    this.client = new Client({
      webSocketFactory: () => new SockJS(this.wsUrl),
      reconnectDelay: 5000,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000,
    });

    this.client.onConnect = () => {
      console.log('WebSocket connected successfully');
      this.connectionStatus.next(true);
      this.reconnectAttempts = 0;
      
      this.subscribeToTopics();
    };

    this.client.onDisconnect = () => {
      console.log('WebSocket disconnected');
      this.connectionStatus.next(false);
    };

    this.client.onStompError = (frame) => {
      console.error('WebSocket STOMP error:', frame);
      this.connectionStatus.next(false);
      this.attemptReconnect();
    };

    this.client.onWebSocketError = (error) => {
      console.error('WebSocket connection error:', error);
      this.connectionStatus.next(false);
    };

    this.client.activate();
  }

  private subscribeToTopics() {
    if (!this.client) return;

    this.client.subscribe('/topic/movements', (message: IMessage) => {
      try {
        const movement = JSON.parse(message.body) as StockMovement;
        this.movementSubject.next(movement);
      } catch (error) {
        console.error('Error parsing movement message:', error);
      }
    });

    this.client.subscribe('/topic/locations', (message: IMessage) => {
      try {
        const locations = JSON.parse(message.body) as ShelfLocation[];
        this.locationSubject.next(locations);
      } catch (error) {
        console.error('Error parsing location message:', error);
      }
    });
  }

  private attemptReconnect() {
    if (this.reconnectAttempts >= this.maxReconnectAttempts) {
      console.error('Max reconnection attempts reached');
      return;
    }

    this.reconnectAttempts++;
    console.log(`Attempting reconnection ${this.reconnectAttempts}/${this.maxReconnectAttempts}`);

    timer(5000 * this.reconnectAttempts).subscribe(() => {
      if (!this.client?.active) {
        this.connect();
      }
    });
  }

  disconnect() {
    if (this.client) {
      this.client.deactivate();
      this.client = null;
      this.connectionStatus.next(false);
    }
  }

  isConnected(): boolean {
    return this.connectionStatus.getValue();
  }
}
