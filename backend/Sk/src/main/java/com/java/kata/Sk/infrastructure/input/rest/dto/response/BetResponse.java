package com.java.kata.Sk.infrastructure.input.rest.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BetResponse(
        Long id,
        String customerName,
        BigDecimal amount,
        LocalDateTime time
) {}
