package com.java.kata.Sk.infrastructure.input.rest;

import com.java.kata.Sk.domain.model.auction.Auction;
import com.java.kata.Sk.application.port.in.CreateAuctionUseCase;
import com.java.kata.Sk.application.port.in.ManageAuctionUseCase;
import com.java.kata.Sk.infrastructure.input.rest.dto.request.AuctionRequest;
import com.java.kata.Sk.infrastructure.input.rest.dto.response.AuctionResponse;
import com.java.kata.Sk.infrastructure.input.rest.mapper.AuctionApiMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/auctions")
@RequiredArgsConstructor
@Tag(name = "Auctions", description = "Gestion des enchères")
public class AuctionController {

    private final CreateAuctionUseCase createUseCase;
    private final ManageAuctionUseCase manageUseCase;
    private final AuctionApiMapper mapper;

    @PostMapping
    @Operation(summary = "Créer une enchère")
    public ResponseEntity<AuctionResponse> create(@RequestBody @Valid AuctionRequest request) {
        Auction domain = mapper.toDomain(request);
        Auction saved = createUseCase.createAuction(domain);
        return ResponseEntity.ok(mapper.toResponse(saved));
    }

    @GetMapping
    @Operation(summary = "Lister les enchères")
    public ResponseEntity<List<AuctionResponse>> getAll() {
        return ResponseEntity.ok(
                manageUseCase.getAllAuctions().stream()
                        .map(mapper::toResponse)
                        .toList()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<AuctionResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(
                mapper.toResponse(manageUseCase.getAuctionById(id))
        );
    }


}
