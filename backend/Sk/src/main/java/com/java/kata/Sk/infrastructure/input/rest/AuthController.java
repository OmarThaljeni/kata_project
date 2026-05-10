package com.java.kata.Sk.infrastructure.input.rest;

import com.java.kata.Sk.domain.model.customer.Customer;
import com.java.kata.Sk.application.port.in.ManageCustomerUseCase;
import com.java.kata.Sk.infrastructure.input.rest.dto.request.CustomerRequest;
import com.java.kata.Sk.infrastructure.input.rest.dto.request.LoginRequest;
import com.java.kata.Sk.infrastructure.input.rest.dto.response.CustomerResponse;
import com.java.kata.Sk.infrastructure.input.rest.dto.response.LoginResponse;
import com.java.kata.Sk.infrastructure.input.rest.mapper.CustomerApiMapper;
import com.java.kata.Sk.infrastructure.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "1. Authentication", description = "Gestion des clients")
public class AuthController {
    private final ManageCustomerUseCase customerUseCase;
    private final CustomerApiMapper mapper;
    private final JwtService jwtService;
    @PostMapping("/signup")
    @Operation(summary = "Inscription")
    public ResponseEntity<LoginResponse> signup(@RequestBody @Valid CustomerRequest request) {

        Customer domainCustomer = mapper.toDomain(request);
        Customer savedCustomer = customerUseCase.register(domainCustomer);

        String token = jwtService.generateToken(savedCustomer);

        CustomerResponse customerResponse = mapper.toResponse(savedCustomer);

        return ResponseEntity.ok(new LoginResponse(token, customerResponse));
    }

    @PostMapping("/login")
    @Operation(summary = "Connexion")
    public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest request) {


        Customer loggedUser = customerUseCase.login(request.email(), request.password());


        String token = jwtService.generateToken(loggedUser);

        CustomerResponse customerResponse = mapper.toResponse(loggedUser);

        return ResponseEntity.ok(new LoginResponse(token, customerResponse));
    }

    @GetMapping("/customers/{id}")
    @Operation(summary = "Récupérer infos client (Budget)")
    public ResponseEntity<CustomerResponse> getCustomer(@PathVariable Long id) {
        Customer customer = customerUseCase.getCustomerById(id);
        return ResponseEntity.ok(mapper.toResponse(customer));
    }
}
