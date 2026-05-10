package com.java.kata.Sk.infrastructure.input.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.java.kata.Sk.application.service.BiddingService;
import com.java.kata.Sk.domain.exception.BidTooLowException;
import com.java.kata.Sk.domain.exception.BusinessRuleException;
import com.java.kata.Sk.infrastructure.input.rest.dto.request.PlaceBetRequest;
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
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BidControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BiddingService biddingService;

    @Test
    @DisplayName("Devrait placer une mise avec succès (200 OK)")
    @WithMockUser
    void shouldReturn200_WhenBidIsValid() throws Exception {
        // GIVEN
        PlaceBetRequest request = new PlaceBetRequest(1L, 2L, new BigDecimal("100"), null);
        doNothing().when(biddingService).placeBid(1L, 2L, new BigDecimal("100"), null,false);

        // WHEN & THEN
        mockMvc.perform(post("/api/v1/bets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Devrait retourner 400 Bad Request si une règle métier est violée")
    @WithMockUser
    void shouldReturn400_WhenServiceThrowsBusinessException() throws Exception {
        //  GIVEN
        PlaceBetRequest request = new PlaceBetRequest(1L, 2L, new BigDecimal("50"), null);

        BusinessRuleException exception = new BidTooLowException(new BigDecimal("100"), new BigDecimal("50"));
        doThrow(exception)
                .when(biddingService)
                .placeBid(any(), any(), any(), any(), anyBoolean());

        //  WHEN & THEN (Exécution et Vérification)
        mockMvc.perform(post("/api/v1/bets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

    }
}