package com.java.kata.Sk.application.port.out;

import com.java.kata.Sk.domain.model.auction.Auction;


public interface AuctionSchedulerPort {
    void startSync();

    void scheduleAuction(Auction auction);

    void triggerOpen(Long auctionId);

    void triggerClose(Long auctionId);
}