package com.java.kata.Sk.application.service.auction;

import com.java.kata.Sk.application.port.out.*;
import com.java.kata.Sk.domain.model.auction.Auction;
import com.java.kata.Sk.domain.model.bet.Bet;
import com.java.kata.Sk.domain.model.customer.Customer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuctionFinancialService {

    private final BetRepositoryPort betRepo;
    private final CustomerRepositoryPort customerRepo;
    private final AuctionNotificationPort notificationPort;

    @Transactional
    public void processAuctionPayments(Auction auction) {

        List<Bet> bets = betRepo.findAllByAuctionId(auction.getId());

        Long winnerId = auction.getCurrentWinner() != null
                ? auction.getCurrentWinner().getId()
                : -1L;

        BigDecimal winningPrice = auction.getCurrentPrice() != null
                ? auction.getCurrentPrice()
                : BigDecimal.ZERO;

        Map<Long, BigDecimal> exposure = new HashMap<>();

        for (Bet bet : bets) {
            BigDecimal value = bet.getMaxAutoBidAmount() != null
                    ? bet.getMaxAutoBidAmount()
                    : bet.getAmount();

            exposure.merge(bet.getCustomerId(), value, BigDecimal::max);
        }

        exposure.forEach((customerId, lockedAmount) -> {

            Customer customer = customerRepo.findById(customerId)
                    .orElseThrow(() -> new RuntimeException("Customer not found"));

            BigDecimal finalCost = customerId.equals(winnerId)
                    ? winningPrice
                    : BigDecimal.ZERO;

            customer.releaseFunds(lockedAmount, finalCost);

            customerRepo.save(customer);

            notificationPort.notifyCustomerUpdate(customer);
        });
    }
}