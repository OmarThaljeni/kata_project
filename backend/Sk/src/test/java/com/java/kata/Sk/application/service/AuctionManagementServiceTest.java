package com.java.kata.Sk.application.service;

import com.java.kata.Sk.application.port.out.AuctionNotificationPort;
import com.java.kata.Sk.application.port.out.AuctionRepositoryPort;
import com.java.kata.Sk.application.port.out.AuctionSchedulerPort;
import com.java.kata.Sk.application.service.auction.AuctionManagementService;
import com.java.kata.Sk.domain.exception.AuctionNotFoundException;
import com.java.kata.Sk.domain.model.auction.Auction;
import com.java.kata.Sk.domain.model.customer.Customer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuctionManagementServiceTest {

    @Mock
    private AuctionRepositoryPort auctionRepo;
    @Mock
    private AuctionNotificationPort notificationPort;
    @Mock
    private AuctionSchedulerPort scheduler;


    @InjectMocks
    private AuctionManagementService auctionManagementService;

    @Test
    void createAuction_ShouldSaveAndScheduleAuction() {

        Auction newAuction = Auction.builder().id(1L).description("PC Gamer").build();
        when(auctionRepo.save(newAuction)).thenReturn(newAuction);


        Auction result = auctionManagementService.createAuction(newAuction);


        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);


        verify(auctionRepo, times(1)).save(newAuction);
        verify(scheduler, times(1)).scheduleAuction(newAuction);
    }

    @Test
    void getAuctionById_WhenExists_ShouldReturnAuction() {

        Auction auction = Auction.builder().id(99L).build();
        when(auctionRepo.findById(99L)).thenReturn(Optional.of(auction));


        Auction result = auctionManagementService.getAuctionById(99L);


        assertThat(result.getId()).isEqualTo(99L);
    }

    @Test
    void getAuctionById_WhenNotFound_ShouldThrowException() {

        when(auctionRepo.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> auctionManagementService.getAuctionById(99L))
                .isInstanceOf(AuctionNotFoundException.class);
    }

    @Test
    void closeExpiredAuctions_ShouldCloseAndNotify() {
        Customer winner = Customer.builder().id(42L).build();
        Auction expiredAuction = spy(Auction.builder()
                .id(1L)
                .currentWinner(winner)
                .currentPrice(BigDecimal.valueOf(100))
                .build());

        when(auctionRepo.findAllOpenAndExpired(any())).thenReturn(List.of(expiredAuction));
        when(auctionRepo.save(expiredAuction)).thenReturn(expiredAuction);

        auctionManagementService.closeExpiredAuctions();
        
        verify(expiredAuction, times(1)).close();
        verify(auctionRepo, times(1)).save(expiredAuction);
        verify(notificationPort, times(1)).notifyAuctionUpdate(expiredAuction);
    }
}