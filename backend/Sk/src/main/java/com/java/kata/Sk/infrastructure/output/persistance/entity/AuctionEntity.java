package com.java.kata.Sk.infrastructure.output.persistance.entity;


import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "auctions")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class AuctionEntity {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    @Version

    private Integer version;

    private String description;
    private String imageUrl;

    @Column(precision = 19, scale = 2)
    private BigDecimal currentPrice;

    // Relation JPA
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_winner_id")
    private CustomerEntity currentWinner;

    @Column(name = "current_winning_limit", precision = 19, scale = 2)
    private BigDecimal currentWinningLimit;


    private String status;
}
