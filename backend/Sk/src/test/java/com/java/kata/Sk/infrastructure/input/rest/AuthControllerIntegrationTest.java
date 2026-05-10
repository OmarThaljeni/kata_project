package com.java.kata.Sk.infrastructure.input.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.java.kata.Sk.application.port.in.ManageCustomerUseCase;

import com.java.kata.Sk.domain.model.customer.Customer;

import com.java.kata.Sk.infrastructure.input.rest.dto.request.CustomerRequest;
import com.java.kata.Sk.infrastructure.input.rest.dto.request.LoginRequest;
import com.java.kata.Sk.infrastructure.input.rest.dto.response.CustomerResponse;
import com.java.kata.Sk.infrastructure.input.rest.mapper.CustomerApiMapper;
import com.java.kata.Sk.infrastructure.security.JwtService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;

import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ManageCustomerUseCase customerUseCase;

    @MockitoBean
    private CustomerApiMapper mapper;

    @MockitoBean
    private JwtService jwtService;

    @Test
    @DisplayName("POST /signup - Devrait inscrire ET connecter l'utilisateur (Retourne Token)")
    void shouldRegisterUser() throws Exception {
        // GIVEN
        CustomerRequest request = new CustomerRequest("John Doe", "john@test.com", "password123", BigDecimal.valueOf(1000));
        Customer domainCustomer = Customer.builder().id(1L).email("john@test.com").budget(BigDecimal.valueOf(1000)).build();
        CustomerResponse response = new CustomerResponse(1L, "John Doe", "john@test.com", BigDecimal.valueOf(1000));

        // Mocks
        when(mapper.toDomain(any(CustomerRequest.class))).thenReturn(domainCustomer);
        when(customerUseCase.register(any(Customer.class))).thenReturn(domainCustomer);
        when(mapper.toResponse(any(Customer.class))).thenReturn(response);

        when(jwtService.generateToken(any(Customer.class))).thenReturn("fake-jwt-token-signup");

        // WHEN & THEN
        mockMvc.perform(post("/api/v1/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())

                .andExpect(jsonPath("$.token").value("fake-jwt-token-signup"))
                .andExpect(jsonPath("$.customer.email").value("john@test.com"))
                .andExpect(jsonPath("$.customer.id").value(1));
    }

    @Test
    @DisplayName("POST /login - Devrait retourner un Token ET les infos client")
    void shouldLoginUser() throws Exception {
        // GIVEN
        LoginRequest loginRequest = new LoginRequest("john@test.com", "password123");
        Customer domainCustomer = Customer.builder().id(1L).email("john@test.com").build();
        CustomerResponse customerResponse = new CustomerResponse(1L, "John Doe", "john@test.com", BigDecimal.valueOf(100));

        // Mocks
        when(customerUseCase.login(eq("john@test.com"), eq("password123"))).thenReturn(domainCustomer);
        when(jwtService.generateToken(domainCustomer)).thenReturn("fake-jwt-token-login");
        when(mapper.toResponse(domainCustomer)).thenReturn(customerResponse);

        // WHEN & THEN
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("fake-jwt-token-login"))
                // Chemin JSON déjà correct ici
                .andExpect(jsonPath("$.customer.email").value("john@test.com"));
    }

    @Test
    @DisplayName("GET /customers/{id} - Devrait récupérer les infos du client (Sécurisé)")
    @WithMockUser
    void shouldGetCustomerDetails() throws Exception {
        // GIVEN
        Long userId = 1L;
        Customer domainCustomer = Customer.builder().id(userId).budget(BigDecimal.TEN).build();
        CustomerResponse response = new CustomerResponse(userId, "John", "test@test.com", BigDecimal.TEN);

        when(customerUseCase.getCustomerById(userId)).thenReturn(domainCustomer);
        when(mapper.toResponse(domainCustomer)).thenReturn(response);

        // WHEN & THEN
        mockMvc.perform(get("/api/v1/auth/customers/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.budget").value(10));
    }
}