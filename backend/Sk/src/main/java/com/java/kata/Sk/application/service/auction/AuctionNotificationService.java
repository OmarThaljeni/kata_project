package com.java.kata.Sk.application.service.auction;

import com.java.kata.Sk.application.port.out.AuctionNotificationPort;
import com.java.kata.Sk.domain.model.auction.Auction;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuctionNotificationService {

    private final AuctionNotificationPort notificationPort;

    public void notifyAuctionClosed(Auction auction) {
        notificationPort.notifyAuctionUpdate(auction);
    }
}