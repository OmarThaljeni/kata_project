package com.java.kata.Sk.infrastructure.output.persistance.adapter;

import com.java.kata.Sk.domain.model.auction.Auction;
import com.java.kata.Sk.domain.model.customer.Customer;
import com.java.kata.Sk.application.port.out.AuctionNotificationPort;
import com.java.kata.Sk.infrastructure.input.rest.mapper.AuctionApiMapper;
import com.java.kata.Sk.infrastructure.input.rest.mapper.CustomerApiMapper;
import com.java.kata.Sk.application.service.SseRegistryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SseNotificationAdapter implements AuctionNotificationPort {

    private final SseRegistryService sseService;
    private final AuctionApiMapper auctionMapper;
    private final CustomerApiMapper customerMapper;

    @Override
    public void notifyAuctionUpdate(Auction auction) {
        var response = auctionMapper.toResponse(auction);
        sseService.broadcastAuction(response);
    }

    @Override
    public void notifyCustomerUpdate(Customer customer) {
        var response = customerMapper.toResponse(customer);
        sseService.sendToCustomer(customer.getId(), response);
    }
}
