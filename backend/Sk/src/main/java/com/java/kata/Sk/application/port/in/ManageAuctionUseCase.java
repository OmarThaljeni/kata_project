package com.java.kata.Sk.application.port.in;

import com.java.kata.Sk.domain.model.auction.Auction;

import java.util.List;

public interface ManageAuctionUseCase {
    List<Auction> getAllAuctions();
    Auction getAuctionById(Long id);
    void closeExpiredAuctions();
}