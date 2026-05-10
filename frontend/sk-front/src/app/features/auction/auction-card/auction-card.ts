import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Auction } from '../../../core/models/auction.types';
@Component({
  selector: 'app-auction-card',
   standalone: true,
  imports: [CommonModule],
  templateUrl: './auction-card.html',
  styleUrl: './auction-card.css',
})
export class AuctionCard {
  @Input({ required: true }) auction!: Auction;
  @Output() bidClick = new EventEmitter<Auction>();

  onBid() {
    this.bidClick.emit(this.auction);
  }
}

