import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Auction, BidExecutionResponse, PlaceBetRequest } from '../../core/models/auction.types';

@Injectable({ providedIn: 'root' })
export class AuctionService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api/v1';

  getAllAuctions(): Observable<Auction[]> {
    return this.http.get<Auction[]>(`${this.apiUrl}/auctions`);
  }

 placeBet(request: PlaceBetRequest): Observable<void> {
  return this.http.post<void>(`${this.apiUrl}/bets`, request);
}
}