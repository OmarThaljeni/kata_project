import {
  Injectable,
  Inject,
  PLATFORM_ID,
  NgZone,
  OnDestroy
} from '@angular/core';

import { isPlatformBrowser } from '@angular/common';

import {
  Observable,
  shareReplay
} from 'rxjs';

import {
  AuctionResponse,
  User
} from '../models/auction.types';

@Injectable({
  providedIn: 'root'
})
export class SseService implements OnDestroy {

  private readonly apiUrl = 'http://localhost:8080/api/v1/sse';

  /**
   * Shared SSE streams
   */
  private auctionUpdates$?: Observable<AuctionResponse>;

  private customerStreams = new Map<number, Observable<User>>();

  constructor(
    @Inject(PLATFORM_ID) private readonly platformId: Object,
    private readonly ngZone: NgZone
  ) {}

  // ============================================================================
  // Public API
  // ============================================================================

  /**
   * Shared auction stream.
   *
   * Prevents opening multiple EventSource connections
   * for multiple subscribers.
   */
  getAuctionUpdates(): Observable<AuctionResponse> {

    if (!this.auctionUpdates$) {

      this.auctionUpdates$ = this.createEventSourceObservable<AuctionResponse>({
        endpoint: '/auctions',
        eventName: 'auction-update'
      }).pipe(
        shareReplay({
          bufferSize: 1,
          refCount: true
        })
      );
    }

    return this.auctionUpdates$;
  }

  /**
   * Shared customer-specific stream.
   *
   * One SSE connection per customerId maximum.
   */
  getCustomerUpdates(customerId: number): Observable<User> {

    const existingStream = this.customerStreams.get(customerId);

    if (existingStream) {
      return existingStream;
    }

    const stream = this.createEventSourceObservable<User>({
      endpoint: `/customer/${customerId}`,
      eventName: 'customer-update'
    }).pipe(
      shareReplay({
        bufferSize: 1,
        refCount: true
      })
    );

    this.customerStreams.set(customerId, stream);

    return stream;
  }

  // ============================================================================
  // Internal Helpers
  // ============================================================================

  /**
   * Generic EventSource factory.
   */
  private createEventSourceObservable<T>(config: {
    endpoint: string;
    eventName: string;
  }): Observable<T> {

    return new Observable<T>(observer => {

      if (!isPlatformBrowser(this.platformId)) {
        observer.complete();
        return;
      }

      const url = this.buildUrl(config.endpoint);

      const eventSource = new EventSource(url);

      const messageHandler = (event: MessageEvent) => {

        this.ngZone.run(() => {

          try {

            const data = JSON.parse(event.data) as T;

            observer.next(data);

          } catch (error) {

            console.error(
              `[SSE] Failed to parse event '${config.eventName}'`,
              error
            );
          }
        });
      };

      eventSource.addEventListener(
        config.eventName,
        messageHandler as EventListener
      );

      eventSource.onerror = (error) => {

        this.ngZone.run(() => {

          console.error(
            `[SSE] Connection error on '${config.eventName}'`,
            error
          );

          observer.error(error);
        });

        eventSource.close();
      };

      /**
       * Cleanup
       */
      return () => {

        eventSource.removeEventListener(
          config.eventName,
          messageHandler as EventListener
        );

        eventSource.close();
      };
    });
  }

  /**
   * Builds SSE URL with optional token.
   */
  private buildUrl(endpoint: string): string {

    const token = this.getToken();

    if (!token) {
      return `${this.apiUrl}${endpoint}`;
    }

    return `${this.apiUrl}${endpoint}?token=${encodeURIComponent(token)}`;
  }

  /**
   * Retrieves auth token safely.
   */
  private getToken(): string | null {

    if (!isPlatformBrowser(this.platformId)) {
      return null;
    }

    return localStorage.getItem('token');
  }

  // ============================================================================
  // Lifecycle
  // ============================================================================

  ngOnDestroy(): void {

    this.customerStreams.clear();
  }
}
