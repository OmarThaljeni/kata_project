package com.java.kata.Sk.application.service;

import com.java.kata.Sk.application.port.out.*;
import com.java.kata.Sk.domain.model.auction.Auction;
import com.java.kata.Sk.domain.model.bet.Bet;
import com.java.kata.Sk.domain.model.customer.Customer;
import com.java.kata.Sk.application.port.in.PlaceBidUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class BiddingService implements PlaceBidUseCase {

    private final AuctionRepositoryPort auctionRepo;
    private final CustomerRepositoryPort customerRepo;
    private final AuctionNotificationPort notificationPort;
    private final BetRepositoryPort betRepo;

    private static final BigDecimal BID_STEP = BigDecimal.ONE;


    @Override
    @Transactional
    public void placeBid(Long auctionId, Long customerId, BigDecimal amount, BigDecimal maxAutoBidAmount, boolean isAutomatic) {

        Auction auction = auctionRepo.findById(auctionId)
                .orElseThrow(() -> new RuntimeException("Enchère non trouvée"));
        Customer bidder = customerRepo.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        auction.placeAutomaticBid(bidder, amount, maxAutoBidAmount);

        BigDecimal alreadyLocked = betRepo.findTopByAuctionIdAndCustomerIdOrderByAmountDesc(auctionId, customerId)
                .map(bet -> bet.getMaxAutoBidAmount() != null ? bet.getMaxAutoBidAmount() : bet.getAmount())
                .orElse(BigDecimal.ZERO);

        BigDecimal totalCommitment = (maxAutoBidAmount != null) ? maxAutoBidAmount : amount;


        bidder.secureFunds(totalCommitment, alreadyLocked);


        Bet newBet = Bet.builder()
                .auctionId(auctionId)
                .customerId(customerId)
                .amount(amount)
                .maxAutoBidAmount(maxAutoBidAmount)
                .isAutomatic(isAutomatic)
                .createdAt(LocalDateTime.now())
                .build();


        betRepo.save(newBet);
        auctionRepo.save(auction);
        customerRepo.save(bidder);


        notificationPort.notifyAuctionUpdate(auction);
        notificationPort.notifyCustomerUpdate(bidder);

        log.info("Mise validée par le domaine. Nouveau prix : {}", auction.getCurrentPrice());
    }


}