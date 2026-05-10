package com.java.kata.Sk.application.port.in;

import com.java.kata.Sk.domain.model.auction.Auction;

public interface CreateAuctionUseCase {

    Auction createAuction(Auction auction);
}
