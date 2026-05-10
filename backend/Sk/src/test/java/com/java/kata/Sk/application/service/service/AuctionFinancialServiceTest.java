package com.java.kata.Sk.application.service.service;

import com.java.kata.Sk.application.port.out.*;
import com.java.kata.Sk.application.service.auction.AuctionFinancialService;
import com.java.kata.Sk.domain.model.auction.Auction;
import com.java.kata.Sk.domain.model.bet.Bet;
import com.java.kata.Sk.domain.model.customer.Customer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class AuctionFinancialServiceTest {

    @Mock BetRepositoryPort betRepo;
    @Mock CustomerRepositoryPort customerRepo;
    @Mock AuctionNotificationPort notificationPort;

    @InjectMocks
    AuctionFinancialService service;

    @Test
    void should_releaseFunds_correctly_whenAuctionHasWinner() {

        Auction auction = Auction.builder()
                .id(1L)
                .currentPrice(BigDecimal.valueOf(200))
                .build();

        Bet bet = Bet.builder()
                .customerId(1L)
                .amount(BigDecimal.valueOf(150))
                .maxAutoBidAmount(BigDecimal.valueOf(300))
                .build();

        Customer customer = mock(Customer.class);

        when(betRepo.findAllByAuctionId(1L)).thenReturn(List.of(bet));
        when(customerRepo.findById(1L)).thenReturn(Optional.of(customer));

        service.processAuctionPayments(auction);

        verify(customer).releaseFunds(any(), any());
        verify(customerRepo).save(customer);
        verify(notificationPort).notifyCustomerUpdate(customer);
    }

    @Test
    void should_useZeroCost_whenCustomerIsNotWinner() {

        Auction auction = Auction.builder()
                .id(1L)
                .currentWinner(Customer.builder().id(99L).build())
                .currentPrice(BigDecimal.valueOf(100))
                .build();

        Bet bet = Bet.builder()
                .customerId(1L)
                .amount(BigDecimal.valueOf(50))
                .build();

        Customer customer = mock(Customer.class);

        when(betRepo.findAllByAuctionId(1L)).thenReturn(List.of(bet));
        when(customerRepo.findById(1L)).thenReturn(Optional.of(customer));

        service.processAuctionPayments(auction);

        verify(customer).releaseFunds(any(), eq(BigDecimal.ZERO));
    }
}