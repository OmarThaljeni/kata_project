package com.java.kata.Sk.infrastructure.input.rest.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record CustomerRequest(
        @NotBlank String fullName,
        @Email @NotBlank String email,
        @NotBlank String password,
        @PositiveOrZero(message = "Le budget doit être positif")
        BigDecimal budget
) {}
