package com.java.kata.Sk.domain.model.bet;

import lombok.Builder;
import lombok.Getter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class Bet {
    private Long id;
    private Long auctionId;
    private Long customerId;
    private BigDecimal amount;
    private BigDecimal maxAutoBidAmount;
    private boolean isAutomatic;

    private LocalDateTime createdAt;
}
