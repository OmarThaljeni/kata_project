package com.java.kata.Sk.infrastructure.input.rest.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AuctionResponse(
        Long id,
        String description,
        String imageUrl,
        BigDecimal currentPrice,
        String currentWinnerName,
        Long currentWinnerId,
        String status,
        LocalDateTime startTime,
        LocalDateTime endTime
) {}
