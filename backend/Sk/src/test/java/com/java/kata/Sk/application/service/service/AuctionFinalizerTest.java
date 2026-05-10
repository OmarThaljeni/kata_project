package com.java.kata.Sk.application.service.service;

import com.java.kata.Sk.application.service.auction.AuctionFinalizerService;
import com.java.kata.Sk.application.service.auction.AuctionFinancialService;
import com.java.kata.Sk.application.service.auction.AuctionLifecycleService;
import com.java.kata.Sk.application.service.auction.AuctionNotificationService;
import com.java.kata.Sk.domain.model.auction.Auction;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import static org.mockito.Mockito.*;

class AuctionFinalizerTest {

    @Mock
    AuctionLifecycleService lifecycleService;
    @Mock
    AuctionFinancialService financialService;
    @Mock
    AuctionNotificationService notificationService;

    @InjectMocks
    AuctionFinalizerService finalizerService;

    @Test
    void should_finalizeAuction_inCorrectOrder() {

        Long auctionId = 1L;
        Auction auction = Auction.builder().id(auctionId).build();

        when(lifecycleService.closeAuction(auctionId)).thenReturn(auction);

        finalizerService.finalizeAuction(auctionId);

        InOrder inOrder = inOrder(lifecycleService, financialService, notificationService);

        inOrder.verify(lifecycleService).closeAuction(auctionId);
        inOrder.verify(financialService).processAuctionPayments(auction);
        inOrder.verify(notificationService).notifyAuctionClosed(auction);
    }
}