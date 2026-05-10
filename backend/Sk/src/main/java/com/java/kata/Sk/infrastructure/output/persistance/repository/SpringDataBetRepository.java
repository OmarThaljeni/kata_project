package com.java.kata.Sk.infrastructure.output.persistance.repository;

import com.java.kata.Sk.infrastructure.output.persistance.entity.BetEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataBetRepository extends JpaRepository<BetEntity,Long> {
    List<BetEntity> findByAuctionId(Long auctionId);
    Optional<BetEntity> findTopByAuctionIdAndCustomer_IdOrderByAmountDesc(Long auctionId, Long customerId);
}
