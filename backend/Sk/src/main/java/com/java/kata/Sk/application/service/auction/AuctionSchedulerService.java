package com.java.kata.Sk.application.service.auction;

import com.java.kata.Sk.application.port.out.AuctionRepositoryPort;
import com.java.kata.Sk.application.port.out.AuctionSchedulerPort;
import com.java.kata.Sk.domain.model.auction.Auction;
import com.java.kata.Sk.domain.model.auction.AuctionStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuctionSchedulerService implements AuctionSchedulerPort {

    private final AuctionRepositoryPort auctionRepo;
    private final AuctionFinalizerService finalizerService;

    private AuctionSchedulerPort self;

    @Autowired
    public void setSelf(@Lazy AuctionSchedulerPort self) {
        this.self = self;
    }

    private final ScheduledExecutorService scheduler =
            Executors.newScheduledThreadPool(10);

    private final Map<String, ScheduledFuture<?>> scheduledTasks =
            new ConcurrentHashMap<>();

    // ---------------- INIT ----------------

    @Override
    @EventListener(ApplicationReadyEvent.class)
    public void startSync() {
        log.info("Rescheduling auctions...");

        List<Auction> activeAuctions = auctionRepo.findAllNotClosed();

        activeAuctions.forEach(this::scheduleAuction);

        log.info("{} auctions rescheduled.", activeAuctions.size());
    }

    // ---------------- SCHEDULING ----------------

    @Override
    public void scheduleAuction(Auction auction) {

        if (auction.getStatus() == AuctionStatus.PENDING) {
            scheduleTask(auction.getId(), auction.getStartTime(), "OPEN");
        }

        if (auction.getStatus() == AuctionStatus.PENDING
                || auction.getStatus() == AuctionStatus.OPEN) {
            scheduleTask(auction.getId(), auction.getEndTime(), "CLOSE");
        }
    }

    private void scheduleTask(Long auctionId,
                              LocalDateTime targetTime,
                              String action) {

        long delayMs = Duration.between(LocalDateTime.now(), targetTime)
                .toMillis();

        if (delayMs <= 0) return;

        String key = auctionId + "_" + action;

        ScheduledFuture<?> existing = scheduledTasks.get(key);
        if (existing != null) {
            existing.cancel(false);
        }

        ScheduledFuture<?> future = scheduler.schedule(() -> {
            try {
                if ("OPEN".equals(action)) {
                    self.triggerOpen(auctionId);
                } else {
                    self.triggerClose(auctionId);
                }
                scheduledTasks.remove(key);
            } catch (Exception e) {
                log.error("Scheduler error auction {}", auctionId, e);
            }
        }, delayMs, TimeUnit.MILLISECONDS);

        scheduledTasks.put(key, future);

        log.info("Scheduled {} in {}s for auction {}",
                action, delayMs / 1000, auctionId);
    }

    // ---------------- TRIGGERS (CLEAN) ----------------

    @Override
    public void triggerOpen(Long auctionId) {
        log.info("Opening auction {}", auctionId);
        // future: lifecycleService.openAuction(auctionId);
    }

    @Override
    public void triggerClose(Long auctionId) {
        log.info("Closing auction {}", auctionId);

        finalizerService.finalizeAuction(auctionId);
    }
}