package com.java.kata.Sk.infrastructure.input.rest;

import com.java.kata.Sk.application.service.SseRegistryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/v1/sse")
@RequiredArgsConstructor
@Tag(name = "SSE Streaming", description = "Endpoints pour les flux temps réel")
public class SseController {

    private final SseRegistryService sseService;

    @GetMapping(path = "/auctions", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "S'abonner aux mises à jour des enchères (Public)")
    public SseEmitter subscribeToAuctions() {
        return sseService.registerAuctionClient();
    }

    @GetMapping(path = "/customer/{id}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "S'abonner aux mises à jour perso (Budget)")
    public SseEmitter subscribeToCustomer(@PathVariable Long id) {
        return sseService.registerCustomerClient(id);
    }
}
