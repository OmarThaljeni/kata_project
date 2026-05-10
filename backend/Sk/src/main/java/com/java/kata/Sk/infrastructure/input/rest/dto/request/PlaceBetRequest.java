package com.java.kata.Sk.infrastructure.input.rest.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PlaceBetRequest(
        @NotNull Long auctionId,
        @NotNull Long customerId,
        @NotNull @Positive BigDecimal amount,
        @Positive BigDecimal maxAutoBidAmount
) {}