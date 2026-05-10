package com.java.kata.Sk.infrastructure.input.rest.dto.response;

import java.math.BigDecimal;

public record CustomerResponse(
        Long id,
        String fullName,
        String email,
        BigDecimal budget
) {}
