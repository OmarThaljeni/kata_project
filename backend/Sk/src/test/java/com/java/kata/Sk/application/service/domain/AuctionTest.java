package com.java.kata.Sk.application.service.domain;

import com.java.kata.Sk.domain.model.auction.Auction;
import com.java.kata.Sk.domain.model.auction.AuctionStatus;
import com.java.kata.Sk.domain.exception.AuctionNotActiveException;
import com.java.kata.Sk.domain.exception.BidTooLowException;
import com.java.kata.Sk.domain.model.customer.Customer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class AuctionTest {

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private Auction activeAuction(BigDecimal currentPrice) {
        return Auction.builder()
                .id(1L)
                .status(AuctionStatus.OPEN)
                .startTime(LocalDateTime.now().minusMinutes(10))
                .endTime(LocalDateTime.now().plusMinutes(10))
                .currentPrice(currentPrice)
                .build();
    }

    private Customer customer(long id) {
        return Customer.builder().id(id).build();
    }

    // -------------------------------------------------------------------------
    // close()
    // -------------------------------------------------------------------------

    @Test
    void should_closeAuction_whenAuctionIsOpen() {
        Auction auction = Auction.builder()
                .status(AuctionStatus.OPEN)
                .build();

        auction.close();

        assertEquals(AuctionStatus.CLOSED, auction.getStatus());
    }

    @Test
    void should_notChangeStatus_whenAlreadyClosed() {
        Auction auction = Auction.builder()
                .status(AuctionStatus.CLOSED)
                .build();

        auction.close();

        assertEquals(AuctionStatus.CLOSED, auction.getStatus());
    }

    // -------------------------------------------------------------------------
    // placeManualBid()
    // -------------------------------------------------------------------------

    @Test
    void should_setWinnerAndPrice_whenFirstManualBid() {
        Customer bidder = customer(1L);
        Auction auction = activeAuction(BigDecimal.valueOf(50));

        auction.placeManualBid(bidder, BigDecimal.valueOf(100));

        assertEquals(bidder, auction.getCurrentWinner());
        assertEquals(BigDecimal.valueOf(100), auction.getCurrentPrice());
    }

    @Test
    void should_updatePrice_whenCurrentWinnerRaisesManualBid() {
        Customer bidder = customer(1L);
        Auction auction = activeAuction(BigDecimal.valueOf(50));

        auction.placeManualBid(bidder, BigDecimal.valueOf(100));
        auction.placeManualBid(bidder, BigDecimal.valueOf(150));

        assertEquals(bidder, auction.getCurrentWinner());
        assertEquals(BigDecimal.valueOf(150), auction.getCurrentPrice());
    }

    @Test
    void should_transferLead_whenNewBidderOutbidsManually() {
        Customer first  = customer(1L);
        Customer second = customer(2L);
        Auction auction = activeAuction(BigDecimal.valueOf(50));

        auction.placeManualBid(first,  BigDecimal.valueOf(100));
        auction.placeManualBid(second, BigDecimal.valueOf(200));

        assertEquals(second, auction.getCurrentWinner());
        assertEquals(BigDecimal.valueOf(200), auction.getCurrentPrice());
    }

    @Test
    void should_throwBidTooLow_whenManualBidDoesNotBeatCurrentPrice() {
        Customer bidder = customer(1L);
        Auction auction = activeAuction(BigDecimal.valueOf(100));

        assertThrows(BidTooLowException.class,
                () -> auction.placeManualBid(bidder, BigDecimal.valueOf(100)));
    }

    @Test
    void should_throwAuctionNotActive_whenManualBidOnClosedAuction() {
        Customer bidder = customer(1L);
        Auction auction = Auction.builder()
                .id(1L)
                .status(AuctionStatus.CLOSED)
                .startTime(LocalDateTime.now().minusMinutes(10))
                .endTime(LocalDateTime.now().plusMinutes(10))
                .build();

        assertThrows(AuctionNotActiveException.class,
                () -> auction.placeManualBid(bidder, BigDecimal.valueOf(100)));
    }

    // -------------------------------------------------------------------------
    // placeAutomaticBid()
    // -------------------------------------------------------------------------

    @Test
    void should_setWinnerAndPrice_whenFirstAutomaticBid() {
        Customer bidder = customer(1L);
        Auction auction = activeAuction(BigDecimal.valueOf(50));

        auction.placeAutomaticBid(bidder, BigDecimal.valueOf(100), BigDecimal.valueOf(200));

        assertEquals(bidder, auction.getCurrentWinner());
        assertEquals(BigDecimal.valueOf(100), auction.getCurrentPrice());
        assertEquals(BigDecimal.valueOf(200), auction.getCurrentWinningLimit());
    }

    @Test
    void should_raiseLimit_whenCurrentWinnerIncreasesTheirAutomaticCeiling() {
        Customer bidder = customer(1L);
        Auction auction = activeAuction(BigDecimal.valueOf(50));

        auction.placeAutomaticBid(bidder, BigDecimal.valueOf(100), BigDecimal.valueOf(200));
        auction.placeAutomaticBid(bidder, BigDecimal.valueOf(100), BigDecimal.valueOf(300));

        assertEquals(bidder, auction.getCurrentWinner());
        assertEquals(BigDecimal.valueOf(300), auction.getCurrentWinningLimit());
    }

    @Test
    void should_defenderKeepLead_whenDefenderLimitBeatsChallenger() {
        Customer defender   = customer(1L);
        Customer challenger = customer(2L);
        Auction auction = activeAuction(BigDecimal.valueOf(50));

        // Defender sets a high ceiling
        auction.placeAutomaticBid(defender,   BigDecimal.valueOf(100), BigDecimal.valueOf(300));
        // Challenger's ceiling is lower
        auction.placeAutomaticBid(challenger, BigDecimal.valueOf(200), BigDecimal.valueOf(250));

        // Defender retains lead; price advances to challengerLimit + 1
        assertEquals(defender, auction.getCurrentWinner());
        assertEquals(BigDecimal.valueOf(251), auction.getCurrentPrice());
    }

    @Test
    void should_challengerTakeLead_whenChallengerLimitExceedsDefender() {
        Customer defender   = customer(1L);
        Customer challenger = customer(2L);
        Auction auction = activeAuction(BigDecimal.valueOf(50));

        auction.placeAutomaticBid(defender,   BigDecimal.valueOf(100), BigDecimal.valueOf(200));
        auction.placeAutomaticBid(challenger, BigDecimal.valueOf(150), BigDecimal.valueOf(300));

        // Challenger wins; price advances to defenderLimit + 1
        assertEquals(challenger, auction.getCurrentWinner());
        assertEquals(BigDecimal.valueOf(201), auction.getCurrentPrice());
    }

    @Test
    void should_throwIllegalArgument_whenMaxLimitLowerThanBidAmount() {
        Customer bidder = customer(1L);
        Auction auction = activeAuction(BigDecimal.valueOf(50));

        assertThrows(IllegalArgumentException.class,
                () -> auction.placeAutomaticBid(
                        bidder,
                        BigDecimal.valueOf(200), // bid
                        BigDecimal.valueOf(100)  // limit < bid → invalid
                ));
    }

    @Test
    void should_throwBidTooLow_whenAutomaticBidDoesNotBeatCurrentPrice() {
        Customer bidder = customer(1L);
        Auction auction = activeAuction(BigDecimal.valueOf(100));

        assertThrows(BidTooLowException.class,
                () -> auction.placeAutomaticBid(
                        bidder,
                        BigDecimal.valueOf(100),
                        BigDecimal.valueOf(200)
                ));
    }

    @Test
    void should_throwAuctionNotActive_whenAutomaticBidOnExpiredAuction() {
        Customer bidder = customer(1L);
        Auction auction = Auction.builder()
                .id(1L)
                .status(AuctionStatus.OPEN)
                .startTime(LocalDateTime.now().minusMinutes(30))
                .endTime(LocalDateTime.now().minusMinutes(1)) // already ended
                .build();

        assertThrows(AuctionNotActiveException.class,
                () -> auction.placeAutomaticBid(
                        bidder,
                        BigDecimal.valueOf(100),
                        BigDecimal.valueOf(200)
                ));
    }
}
