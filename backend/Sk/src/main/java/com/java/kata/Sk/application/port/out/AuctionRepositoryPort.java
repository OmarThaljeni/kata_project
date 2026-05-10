package com.java.kata.Sk.application.port.out;


import com.java.kata.Sk.domain.model.auction.Auction;
import com.java.kata.Sk.domain.model.auction.AuctionStatus;
import com.java.kata.Sk.infrastructure.output.persistance.entity.AuctionEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AuctionRepositoryPort {
    Auction save(Auction auction);
    Optional<Auction> findById(Long id);
    List<Auction> findAll();
    void deleteAll();
    List<Auction> findAllOpenAndExpired(LocalDateTime now);
    List<Auction> findAllNotClosed();
    /**
     * Optimized query to avoid N+1 problem when accessing winners.
     */
    @Query("""
            SELECT a
            FROM AuctionEntity a
            LEFT JOIN FETCH a.currentWinner
            WHERE a.status = :status
            """)
    List<AuctionEntity> findAllWithWinnerByStatus(
            @Param("status") AuctionStatus status
    );

    @Query("""
            SELECT a
            FROM AuctionEntity a
            LEFT JOIN FETCH a.currentWinner
            WHERE a.id = :id
            """)
    Optional<AuctionEntity> findByIdWithWinner(
            @Param("id") Long id
    );

}
