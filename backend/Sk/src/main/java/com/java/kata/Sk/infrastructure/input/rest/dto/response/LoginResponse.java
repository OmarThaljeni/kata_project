package com.java.kata.Sk.infrastructure.input.rest.dto.response;

public record LoginResponse(
        String token,
        CustomerResponse customer
) {}
