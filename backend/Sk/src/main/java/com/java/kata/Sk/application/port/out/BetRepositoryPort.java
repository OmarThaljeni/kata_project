package com.java.kata.Sk.application.port.out;

import com.java.kata.Sk.domain.model.bet.Bet;

import java.util.List;
import java.util.Optional;

public interface BetRepositoryPort {
    List<Bet> findAllByAuctionId( Long auctionId);
    Bet save(final Bet bet);
    void deleteAll();
    Optional<Bet> findTopByAuctionIdAndCustomerIdOrderByAmountDesc(Long auctionId, Long customerId);
}
