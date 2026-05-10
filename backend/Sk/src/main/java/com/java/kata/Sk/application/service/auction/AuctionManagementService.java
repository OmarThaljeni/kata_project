package com.java.kata.Sk.application.service.auction;

import com.java.kata.Sk.application.port.out.*;
import com.java.kata.Sk.domain.exception.AuctionNotFoundException;
import com.java.kata.Sk.domain.model.auction.Auction;
import com.java.kata.Sk.domain.model.auction.AuctionStatus;
import com.java.kata.Sk.domain.model.bet.Bet;
import com.java.kata.Sk.domain.model.customer.Customer;
import com.java.kata.Sk.application.port.in.CreateAuctionUseCase;
import com.java.kata.Sk.application.port.in.ManageAuctionUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuctionManagementService implements CreateAuctionUseCase, ManageAuctionUseCase {

    private final AuctionRepositoryPort auctionRepo;
    private final AuctionNotificationPort notificationPort;
    private final AuctionSchedulerPort scheduler;


    private final BetRepositoryPort betRepo;
    private final CustomerRepositoryPort customerRepo;

    private AuctionManagementService self;

    @Autowired
    public void setSelf(@Lazy AuctionManagementService self) {
        this.self = self;
    }

    @Override
    @Transactional
    public Auction createAuction(Auction auction) {
        Auction savedAuction = auctionRepo.save(auction);
        scheduler.scheduleAuction(savedAuction);
        return savedAuction;
    }

    @Override
    public List<Auction> getAllAuctions() {
        return auctionRepo.findAll();
    }

    @Override
    public Auction getAuctionById(Long id) {
        return auctionRepo.findById(id)
                .orElseThrow(() -> new AuctionNotFoundException(id));
    }

    @Override
    public void closeExpiredAuctions() {
        LocalDateTime now = LocalDateTime.now();
        List<Auction> expiredAuctions = auctionRepo.findAllOpenAndExpired(now);

        if (expiredAuctions.isEmpty()) return;

        log.info("CLÔTURE : {} enchères expirées trouvées.", expiredAuctions.size());

        for (Auction auction : expiredAuctions) {
            try {
                // IMPORTANT : On passe par 'self' pour que Spring intercepte le @Transactional
                self.closeAuction(auction.getId());
            } catch (Exception e) {
                // Si une enchère plante, on attrape l'erreur ici pour que les autres enchères puissent être traitées !
                log.error("Erreur critique lors de la fermeture de l'enchère {}", auction.getId(), e);
            }
        }
    }

    /**
     * Cette méthode doit être 'public' pour que Spring puisse l'intercepter.
     * REQUIRES_NEW garantit que chaque clôture est isolée dans sa propre transaction.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void closeAuction(Long auctionId) {
        Auction auction = auctionRepo.findById(auctionId)
                .orElseThrow(() -> new AuctionNotFoundException(auctionId));

        if (!auction.isActive() && auction.getStatus() == AuctionStatus.CLOSED) {
            log.warn("Enchère {} déjà fermée, action ignorée.", auctionId);
            return;
        }

        // 1. Fermer l'enchère côté métier
        auction.close();

        // 2. Récupérer toutes les offres pour gérer l'argent
        List<Bet> allBets = betRepo.findAllByAuctionId(auctionId);
        Long winnerId = (auction.getCurrentWinner() != null) ? auction.getCurrentWinner().getId() : -1L;
        BigDecimal winningPrice = (auction.getCurrentPrice() != null) ? auction.getCurrentPrice() : BigDecimal.ZERO;

        // 3. Calcul de l'exposition maximum par client (Fonds bloqués)
        Map<Long, BigDecimal> customerMaxExposure = new HashMap<>();
        for (Bet bet : allBets) {
            BigDecimal exposure = (bet.getMaxAutoBidAmount() != null) ? bet.getMaxAutoBidAmount() : bet.getAmount();
            customerMaxExposure.merge(bet.getCustomerId(), exposure, BigDecimal::max);
        }

        // 4. Paiement du gagnant et remboursement des perdants
        customerMaxExposure.forEach((customerId, totalLocked) -> {
            Customer customer = customerRepo.findById(customerId)
                    .orElseThrow(() -> new RuntimeException("Client introuvable " + customerId));

            BigDecimal finalCost = BigDecimal.ZERO;

            if (customerId.equals(winnerId)) {
                finalCost = winningPrice;
                log.info("Client {} GAGNE. Paie {}. Libère {}.", customerId, finalCost, totalLocked.subtract(finalCost));
            } else {
                log.info("Client {} PERD. Remboursement total: {}.", customerId, totalLocked);
            }

            customer.releaseFunds(totalLocked, finalCost);
            customerRepo.save(customer);
            notificationPort.notifyCustomerUpdate(customer);
        });

        // 5. Sauvegarder l'état final de l'enchère et notifier tout le monde
        auctionRepo.save(auction);
        notificationPort.notifyAuctionUpdate(auction);

        log.info("Enchère {} clôturée avec succès.", auctionId);
    }
}