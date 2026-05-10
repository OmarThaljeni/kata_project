package com.java.kata.Sk.infrastructure.output.persistance.repository;

import com.java.kata.Sk.domain.model.auction.AuctionStatus;
import com.java.kata.Sk.infrastructure.output.persistance.entity.AuctionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SpringDataAuctionRepository
        extends JpaRepository<AuctionEntity, Long> {

    @Query("""
            SELECT a
            FROM AuctionEntity a
            LEFT JOIN FETCH a.currentWinner
            """)
    List<AuctionEntity> findAllWithWinner();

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

    @Query("""
            SELECT a
            FROM AuctionEntity a
            LEFT JOIN FETCH a.currentWinner
            WHERE a.status = :status
            AND a.endTime < :now
            """)
    List<AuctionEntity> findAllWithWinnerByStatusAndEndTimeBefore(
            @Param("status") AuctionStatus status,
            @Param("now") LocalDateTime now
    );

    @Query("""
            SELECT a
            FROM AuctionEntity a
            LEFT JOIN FETCH a.currentWinner
            WHERE a.status <> :status
            """)
    List<AuctionEntity> findAllWithWinnerByStatusNot(
            @Param("status") AuctionStatus status
    );
}