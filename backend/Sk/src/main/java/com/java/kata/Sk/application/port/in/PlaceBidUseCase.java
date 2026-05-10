package com.java.kata.Sk.application.port.in;

import java.math.BigDecimal;

public interface PlaceBidUseCase {

    void placeBid(Long auctionId, Long customerId, BigDecimal amount, BigDecimal maxAutoBidAmount,boolean isAutomatic);
}
