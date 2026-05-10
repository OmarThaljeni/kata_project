package com.java.kata.Sk.application.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Slf4j
@Service
public class SseRegistryService {


    private final CopyOnWriteArrayList<SseEmitter> auctionEmitters = new CopyOnWriteArrayList<>();


    private final Map<Long, SseEmitter> customerEmitters = new ConcurrentHashMap<>();



    public SseEmitter registerAuctionClient() {

        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);

        this.auctionEmitters.add(emitter);

        emitter.onCompletion(() -> this.auctionEmitters.remove(emitter));
        emitter.onTimeout(() -> this.auctionEmitters.remove(emitter));

        return emitter;
    }


    public SseEmitter registerCustomerClient(Long customerId) {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);

        this.customerEmitters.put(customerId, emitter);

        Runnable cleanup = () -> this.customerEmitters.remove(customerId);
        emitter.onCompletion(cleanup);
        emitter.onTimeout(cleanup);

        return emitter;
    }


    public void broadcastAuction(Object payload) {
        log.info("Broadcasting Auction Update to {} clients", auctionEmitters.size());
        for (SseEmitter emitter : auctionEmitters) {
            try {
                emitter.send(SseEmitter.event()
                        .name("auction-update")
                        .data(payload));
            } catch (IOException e) {
                log.debug("Client déconnecté lors du broadcast global, suppression de l'émetteur. Cause: {}", e.getMessage());
                auctionEmitters.remove(emitter);
            }
        }
    }

    public void sendToCustomer(Long customerId, Object payload) {
        SseEmitter emitter = customerEmitters.get(customerId);
        if (emitter != null) {
            try {
                log.info(" Sending Budget Update to Customer {}", customerId);
                emitter.send(SseEmitter.event()
                        .name("customer-update")
                        .data(payload));
            } catch (IOException e) {
                log.debug("Client {} déconnecté, suppression de son émetteur privé. Cause: {}", customerId, e.getMessage());
                customerEmitters.remove(customerId);
            }
        }
    }
}
