package com.java.kata.Sk.application.port.out;

import com.java.kata.Sk.domain.model.auction.Auction;
import com.java.kata.Sk.domain.model.customer.Customer;

public interface AuctionNotificationPort {
    void notifyAuctionUpdate(Auction auction);

    void notifyCustomerUpdate(Customer customer);
}
