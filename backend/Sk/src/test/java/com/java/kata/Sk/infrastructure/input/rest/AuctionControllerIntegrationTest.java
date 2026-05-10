package com.java.kata.Sk.infrastructure.input.rest;



import com.fasterxml.jackson.databind.ObjectMapper;

import com.java.kata.Sk.domain.model.auction.Auction;
import com.java.kata.Sk.application.port.in.CreateAuctionUseCase;
import com.java.kata.Sk.application.port.in.ManageAuctionUseCase;
import com.java.kata.Sk.infrastructure.input.rest.dto.request.AuctionRequest;
import com.java.kata.Sk.infrastructure.input.rest.dto.response.AuctionResponse;
import com.java.kata.Sk.infrastructure.input.rest.mapper.AuctionApiMapper;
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
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuctionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CreateAuctionUseCase createUseCase;

    @MockitoBean
    private ManageAuctionUseCase manageUseCase;

    @MockitoBean
    private AuctionApiMapper mapper;



    @Test
    @DisplayName("POST /api/v1/auctions - Devrait créer une enchère et retourner 200")
    @WithMockUser(username = "admin", roles = "USER")
    void shouldCreateAuction() throws Exception {
        // GIVEN
        AuctionRequest request = new AuctionRequest("Vase Ming", "Vase Ming", BigDecimal.valueOf(100),LocalDateTime.now(), LocalDateTime.now().plusHours(2),"Image.jpg");
        Auction domainAuction = Auction.builder().id(1L).description("Vase Ming").build();
        AuctionResponse response = new AuctionResponse(1L, "Vase Ming", "Image.jpg", BigDecimal.valueOf(100), null,null,"OPEN", LocalDateTime.now(),LocalDateTime.now().plusHours(2));

        when(mapper.toDomain(any(AuctionRequest.class))).thenReturn(domainAuction);
        when(createUseCase.createAuction(any(Auction.class))).thenReturn(domainAuction);
        when(mapper.toResponse(any(Auction.class))).thenReturn(response);

        // WHEN & THEN
        mockMvc.perform(post("/api/v1/auctions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.description").value("Vase Ming"));
    }

    @Test
    @DisplayName("GET /api/v1/auctions - Devrait retourner la liste des enchères")
    @WithMockUser
    void shouldGetAllAuctions() throws Exception {
        // GIVEN
        Auction domainAuction = Auction.builder().id(1L).build();
        AuctionResponse response = new AuctionResponse(1L, "Test", "img", BigDecimal.TEN, "Firas",null, "OPEN",LocalDateTime.now(), LocalDateTime.now().minusHours(2));

        when(manageUseCase.getAllAuctions()).thenReturn(List.of(domainAuction));
        when(mapper.toResponse(domainAuction)).thenReturn(response);

        // WHEN & THEN
        mockMvc.perform(get("/api/v1/auctions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].id").value(1));
    }


}
