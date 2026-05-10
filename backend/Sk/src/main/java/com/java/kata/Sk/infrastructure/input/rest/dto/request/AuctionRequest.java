package com.java.kata.Sk.infrastructure.input.rest.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AuctionRequest(
        @NotBlank String productName,
        @NotBlank String description,
        @NotNull BigDecimal startPrice,
        @NotNull LocalDateTime startTime,
        @NotNull LocalDateTime endTime,
        String imageUrl
) {}
