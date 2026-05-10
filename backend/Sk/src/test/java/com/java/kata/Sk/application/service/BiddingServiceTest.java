package com.java.kata.Sk.application.service;

import com.java.kata.Sk.application.port.out.AuctionNotificationPort;
import com.java.kata.Sk.application.port.out.AuctionRepositoryPort;
import com.java.kata.Sk.application.port.out.BetRepositoryPort;
import com.java.kata.Sk.application.port.out.CustomerRepositoryPort;
import com.java.kata.Sk.domain.exception.InsufficientFundsException;
import com.java.kata.Sk.domain.model.auction.Auction;
import com.java.kata.Sk.domain.model.auction.AuctionStatus;
import com.java.kata.Sk.domain.model.bet.Bet;
import com.java.kata.Sk.domain.model.customer.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class BiddingServiceTest {

    @Mock
    private AuctionRepositoryPort auctionRepo;
    @Mock
    private CustomerRepositoryPort customerRepo;
    @Mock
    private AuctionNotificationPort notificationPort;
    @Mock
    private BetRepositoryPort betRepo;

    @InjectMocks
    private BiddingService biddingService;

    private Auction auction;
    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = Customer.builder()
                .id(1L)
                .fullName("Bob")
                .email("test@test.com")
                .budget(new BigDecimal("100"))
                .build();


        auction = Auction.builder()
                .id(10L)
                .currentPrice(new BigDecimal("50"))
                .currentWinner(null) //
                .currentWinningLimit(null)
                .startTime(LocalDateTime.now().minusHours(1))
                .endTime(LocalDateTime.now().plusHours(1))
                .status(AuctionStatus.OPEN)
                .build();
    }

    @Test
    @DisplayName("Devrait placer une enchère avec succès (Happy Path)")
    void shouldPlaceBidSuccessfully() {
        // GIVEN
        when(auctionRepo.findById(10L)).thenReturn(Optional.of(auction));
        when(customerRepo.findById(1L)).thenReturn(Optional.of(customer));

        when(auctionRepo.save(any(Auction.class))).thenAnswer(i -> i.getArguments()[0]);
        when(customerRepo.save(any(Customer.class))).thenAnswer(i -> i.getArguments()[0]);

        // WHEN
        biddingService.placeBid(10L, 1L, new BigDecimal("60"), null, false);

        // THEN


        assertEquals(new BigDecimal("40"), customer.getBudget());


        assertEquals(new BigDecimal("60"), auction.getCurrentPrice());
        assertEquals(1L, auction.getCurrentWinner().getId());


        verify(betRepo, times(1)).save(any(Bet.class));
        verify(auctionRepo, times(1)).save(auction);
        verify(customerRepo, times(1)).save(customer);


        verify(notificationPort, times(1)).notifyAuctionUpdate(auction);
        verify(notificationPort, times(1)).notifyCustomerUpdate(customer);
    }

    @Test
    @DisplayName("Devrait échouer et NE RIEN SAUVEGARDER si le montant est trop bas")
    void shouldFailIfAmountIsTooLow() {
        // GIVEN
        when(auctionRepo.findById(10L)).thenReturn(Optional.of(auction));
        when(customerRepo.findById(1L)).thenReturn(Optional.of(customer));

        // WHEN & THEN
        assertThrows(InsufficientFundsException.class, () -> {

            biddingService.placeBid(10L, 1L, new BigDecimal("40"), null, false);
        });


        verify(customerRepo, never()).save(any());
        verify(auctionRepo, never()).save(any());
        verify(betRepo, never()).save(any());
    }

    @Test
    @DisplayName("Devrait échouer et NE RIEN SAUVEGARDER si le client n'a pas assez de budget")
    void shouldFailIfBudgetIsInsufficient() {
        // GIVEN
        when(auctionRepo.findById(10L)).thenReturn(Optional.of(auction));
        when(customerRepo.findById(1L)).thenReturn(Optional.of(customer));

        // WHEN & THEN
        assertThrows(InsufficientFundsException.class, () -> {

            biddingService.placeBid(10L, 1L, new BigDecimal("150"), null, false);
        });



        verify(customerRepo, never()).save(any());
        verify(auctionRepo, never()).save(any());
        verify(betRepo, never()).save(any());
    }

    @Test
    @DisplayName("Scénario Auto-Bid : Alice défend automatiquement contre Bob")
    void shouldTriggerAutoBidDefense() {

        Customer alice = Customer.builder().id(99L).fullName("Alice").build();

        auction = Auction.builder()
                .id(10L)
                .currentPrice(new BigDecimal("50"))
                .currentWinner(alice)
                .currentWinningLimit(new BigDecimal("100"))
                .startTime(LocalDateTime.now().minusHours(1))
                .endTime(LocalDateTime.now().plusHours(1))
                .status(AuctionStatus.OPEN)
                .build();

        // Mocks
        when(auctionRepo.findById(10L)).thenReturn(Optional.of(auction));
        when(customerRepo.findById(1L)).thenReturn(Optional.of(customer));
        when(auctionRepo.save(any(Auction.class))).thenAnswer(i -> i.getArguments()[0]);

        when(customerRepo.save(any(Customer.class))).thenAnswer(i -> i.getArguments()[0]);

        // WHEN
        biddingService.placeBid(10L, 1L, new BigDecimal("60"), null, false);

        // THEN
        assertEquals(new BigDecimal("61"), auction.getCurrentPrice());
        assertEquals(99L, auction.getCurrentWinner().getId());

        verify(auctionRepo, times(1)).save(auction);
    }
}