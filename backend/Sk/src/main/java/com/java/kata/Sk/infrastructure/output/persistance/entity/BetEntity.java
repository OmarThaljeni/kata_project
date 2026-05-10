package com.java.kata.Sk.infrastructure.output.persistance.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BetEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private CustomerEntity customer;

    @ManyToOne(fetch = FetchType.LAZY)
    private AuctionEntity auction;

    @Column(precision = 19, scale = 2)
    private BigDecimal amount;
    @Column(name = "max_auto_bid_amount", precision = 19, scale = 2)
    private BigDecimal maxAutoBidAmount;
    private boolean isAutomatic;
    private LocalDateTime createdAt;
}
