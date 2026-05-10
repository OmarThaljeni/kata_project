package com.java.kata.Sk.infrastructure.input.rest;

import com.java.kata.Sk.application.port.in.FindAllBetsByAuctionIdPort;
import com.java.kata.Sk.domain.model.bet.Bet;
import com.java.kata.Sk.application.port.in.PlaceBidUseCase;
import com.java.kata.Sk.infrastructure.input.rest.dto.BetDTO;
import com.java.kata.Sk.infrastructure.input.rest.dto.request.PlaceBetRequest;
import com.java.kata.Sk.infrastructure.input.rest.mapper.BetApiMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bets")
@RequiredArgsConstructor
@Tag(name = "Bets", description = "Gestion des mises")
public class BetController {

    private final PlaceBidUseCase placeBidUseCase;
    private final FindAllBetsByAuctionIdPort findAllBetsByAuctionIdPort;
    private final BetApiMapper mapper;
    @PostMapping
    @Operation(summary = "Placer une mise")
    public ResponseEntity<?> placeBet(@RequestBody @Valid PlaceBetRequest request) {

            placeBidUseCase.placeBid(
                    request.auctionId(),
                    request.customerId(),
                    request.amount(),
                    request.maxAutoBidAmount(),
                    false
            );
            return ResponseEntity.ok().build();


    }
    @GetMapping("/auctions/{auctionId}")
    @Operation(summary = "Récupérer l'historique des mises d'une enchère")
    public ResponseEntity<List<BetDTO>> getAllBetsByAuctionId(@PathVariable final Long auctionId) {

        List<Bet> bets = findAllBetsByAuctionIdPort.execute(auctionId);

        if (bets.isEmpty()) {
            return ResponseEntity.ok(List.of());
        }

        List<BetDTO> betDTOs = mapper.toDTOList(bets);

        return ResponseEntity.ok(betDTOs);
    }

    record ErrorResponse(String detail) {}
}
