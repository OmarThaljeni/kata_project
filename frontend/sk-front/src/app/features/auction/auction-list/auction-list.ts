import {
  Component,
  DestroyRef,
  OnInit,
  inject,
  signal
} from '@angular/core';

import { CommonModule } from '@angular/common';

import {
  FormBuilder,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';

import { HttpErrorResponse } from '@angular/common/http';

import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

import {
  Auction,
  AuctionResponse,
  PlaceBetRequest
} from '../../../core/models/auction.types';

import { AuthService } from '../../../core/auth/auth';

import { AuctionService } from '../auction';

import { AuctionCard } from '../auction-card/auction-card';

import { ToastService } from '../../../shared/toast.service';

import { SseService } from '../../../core/services/sse.service';

@Component({
  selector: 'app-auction-list',
  standalone: true,
  imports: [
    CommonModule,
    AuctionCard,
    ReactiveFormsModule
  ],
  templateUrl: './auction-list.html'
})
export class AuctionListComponent implements OnInit {

  // ============================================================================
  // Dependencies
  // ============================================================================

  private readonly toastService = inject(ToastService);

  private readonly auctionService = inject(AuctionService);

  private readonly authService = inject(AuthService);

  private readonly fb = inject(FormBuilder);

  private readonly sseService = inject(SseService);

  private readonly destroyRef = inject(DestroyRef);

  // ============================================================================
  // State
  // ============================================================================

  readonly auctions = signal<Auction[]>([]);

  readonly selectedAuction = signal<Auction | null>(null);

  readonly isLoading = signal(false);

  // ============================================================================
  // Form
  // ============================================================================

  readonly bidForm = this.fb.group({
    amount: [
      0,
      [
        Validators.required,
        Validators.min(1)
      ]
    ],
    maxAutoBidAmount: [null as number | null]
  });

  // ============================================================================
  // Lifecycle
  // ============================================================================

  ngOnInit(): void {

    this.loadAuctions();

    this.listenToAuctionUpdates();
  }

  // ============================================================================
  // Data Loading
  // ============================================================================

  private loadAuctions(): void {

    this.auctionService.getAllAuctions()
      .pipe(
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe({
        next: auctions => {
          this.auctions.set(auctions);
        },
        error: error => {
          console.error('Failed to load auctions', error);

          this.toastService.showError(
            'Impossible de charger les enchères.'
          );
        }
      });
  }

  private listenToAuctionUpdates(): void {

    this.sseService.getAuctionUpdates()
      .pipe(
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe({
        next: (updatedAuction: AuctionResponse) => {

          console.log(
            '[SSE] Auction update received',
            updatedAuction
          );

          this.auctions.update(currentAuctions =>
            currentAuctions.map(auction =>
              auction.id === updatedAuction.id
                ? {
                  ...auction,
                  ...updatedAuction
                } as Auction
                : auction
            )
          );
        },
        error: error => {

          console.error(
            '[SSE] Auction stream error',
            error
          );

          this.toastService.showError(
            'Connexion temps réel interrompue.'
          );
        }
      });
  }

  // ============================================================================
  // Modal Actions
  // ============================================================================

  openBidModal(auction: Auction): void {

    if (!this.authService.isAuthenticated()) {

      this.toastService.show(
        'Veuillez vous connecter pour enchérir !'
      );

      return;
    }

    this.selectedAuction.set(auction);

    const minimumBid = auction.currentPrice + 1;

    this.bidForm.patchValue({
      amount: minimumBid,
      maxAutoBidAmount: null
    });
  }

  closeModal(): void {

    this.selectedAuction.set(null);

    this.bidForm.reset();
  }

  // ============================================================================
  // Bidding
  // ============================================================================

  submitBid(): void {

    const auction = this.selectedAuction();

    const user = this.authService.currentUser();

    if (!auction || !user || this.bidForm.invalid) {
      return;
    }

    if (auction.currentWinnerId === user.id) {

      this.toastService.showError(
        'Vous menez déjà cette enchère !'
      );

      this.closeModal();

      return;
    }

    const request: PlaceBetRequest = {
      auctionId: auction.id,
      customerId: user.id,
      amount: this.bidForm.value.amount!,
      maxAutoBidAmount:
        this.bidForm.value.maxAutoBidAmount || undefined
    };

    this.isLoading.set(true);

    this.auctionService.placeBet(request)
      .pipe(
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe({
        next: () => {

          this.toastService.show(
            'Enchère validée avec succès !'
          );

          this.closeModal();
        },

        error: (error: HttpErrorResponse) => {

          console.error(
            'Bid submission failed',
            error
          );

          const errorMessage =
            error.error?.detail ||
            "Impossible de placer l'enchère.";

          this.toastService.showError(errorMessage);

          this.isLoading.set(false);
        },

        complete: () => {
          this.isLoading.set(false);
        }
      });
  }
}
