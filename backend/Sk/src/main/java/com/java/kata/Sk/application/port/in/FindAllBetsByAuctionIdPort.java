package com.java.kata.Sk.application.port.in;

import com.java.kata.Sk.domain.model.bet.Bet;

import java.util.List;

public interface FindAllBetsByAuctionIdPort {
    List<Bet> execute(Long auctionId);
}