package com.java.kata.Sk.application.service;

import com.java.kata.Sk.application.port.in.FindAllBetsByAuctionIdPort;
import com.java.kata.Sk.domain.model.bet.Bet;
import com.java.kata.Sk.application.port.out.BetRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FindAllBetsByAuctionIdUseCase implements FindAllBetsByAuctionIdPort {

    private final BetRepositoryPort betPort;

    @Override
    public List<Bet> execute(final Long auctionId) {

        return betPort.findAllByAuctionId(auctionId);
    }
}
