package com.java.kata.Sk.application.service.auction;

import com.java.kata.Sk.application.port.out.AuctionRepositoryPort;
import com.java.kata.Sk.domain.model.auction.Auction;
import com.java.kata.Sk.domain.model.auction.AuctionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuctionLifecycleService {

    private final AuctionRepositoryPort auctionRepo;

    @Transactional
    public Auction closeAuction(Long auctionId) {

        Auction auction = auctionRepo.findById(auctionId)
                .orElseThrow(() -> new RuntimeException("Auction not found"));

        if (auction.getStatus() == AuctionStatus.CLOSED) {
            return auction;
        }

        auction.close();

        return auctionRepo.save(auction);
    }
}