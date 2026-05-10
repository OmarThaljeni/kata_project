package com.java.kata.Sk.application.service.auction;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuctionFinalizerService {

    private final AuctionLifecycleService lifecycleService;
    private final AuctionFinancialService financialService;
    private final AuctionNotificationService notificationService;

    @Transactional
    public void finalizeAuction(Long auctionId) {

        var auction = lifecycleService.closeAuction(auctionId);

        financialService.processAuctionPayments(auction);

        notificationService.notifyAuctionClosed(auction);
    }
}