

export interface User {
  id: number;
  fullName: string;
  email: string;
  budget: number;
  token?: string; 
}

export interface Auction {
  id: number;
  startTime: string;
  endTime: string;
  description: string;
  currentPrice: number;
  currentWinnerName: string | null;
  currentWinnerId:number;
  status?: 'OPEN' | 'CLOSED'|'PENDING';
  imageUrl?: string;
}

export interface PlaceBetRequest {
  auctionId: number;
  customerId: number;
  amount: number;
  maxAutoBidAmount?: number;
}

export interface BidExecutionResponse {
  myBet: {
    amount: number;
    isAutomatic: boolean;
    customerName: string;
  };
  updatedAuction: Auction;
}

export interface AuctionResponse {
  id: number;
  startTime: string;
  endTime: string;
  currentPrice: number;
  

  currentWinnerId: number | null;
  
  
  currentWinnerName: string | null;
  
  description: string;
  imageUrl: string;
 status?: 'OPEN' | 'CLOSED'|'PENDING';
}