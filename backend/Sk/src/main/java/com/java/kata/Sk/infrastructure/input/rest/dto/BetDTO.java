package com.java.kata.Sk.infrastructure.input.rest.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BetDTO(
        Long id,
        Long customerId,
        Long auctionId,
        BigDecimal amount,
        LocalDateTime createdAt,
        BigDecimal maxAutoBidAmount
) {}