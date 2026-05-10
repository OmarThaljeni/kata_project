package com.java.kata.Sk.domain.model.auction;

import com.java.kata.Sk.domain.exception.AuctionNotActiveException;
import com.java.kata.Sk.domain.exception.BidTooLowException;
import com.java.kata.Sk.domain.model.customer.Customer;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class Auction {
    private Long id;
    @Setter
    private Integer version;

    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String description;
    private String imageUrl;

    private BigDecimal currentPrice;
    private Customer currentWinner;
    private BigDecimal currentWinningLimit;

    @Setter
    private AuctionStatus status;

    private static final BigDecimal BID_STEP = BigDecimal.ONE;

    // -------------------------------------------------------------------------
    // Public API — called by the application service with a clear intent
    // -------------------------------------------------------------------------

    /**
     * Records a simple, one-shot manual bid.
     * The bidder does not provide a max-limit; they just want to be the
     * current winner at exactly {@code amount}.
     *
     * @param bidder the customer placing the bid
     * @param amount the explicit amount they wish to bid
     * @throws AuctionNotActiveException if the auction is not currently active
     * @throws BidTooLowException        if {@code amount} does not beat the current price
     */
    public void placeManualBid(Customer bidder, BigDecimal amount) {
        validateBidRules(amount);

        if (hasNoCurrentWinner()) {
            takeLead(bidder, amount, amount);
            return;
        }

        if (isCurrentWinner(bidder)) {
            this.currentPrice = amount;
            return;
        }

        takeLead(bidder, amount, amount);
    }

    /**
     * Records an automatic (proxy) bid.
     * <p>
     * The bidder provides both the minimum amount they are willing to bid
     * right now ({@code amount}) and the absolute ceiling they will never
     * exceed ({@code maxLimit}). The auction engine then resolves the
     * "bidding war" between the stored defender limit and the challenger's
     * limit, advancing the price by {@link #BID_STEP} increments.
     *
     * @param bidder   the customer placing the bid
     * @param amount   the current bid amount (must beat {@link #currentPrice})
     * @param maxLimit the maximum the bidder is willing to pay automatically;
     *                 must be {@code null} or &gt;= {@code amount}
     * @throws IllegalArgumentException  if {@code maxLimit} is lower than {@code amount}
     * @throws AuctionNotActiveException if the auction is not currently active
     * @throws BidTooLowException        if {@code amount} does not beat the current price
     */
    public void placeAutomaticBid(Customer bidder, BigDecimal amount, BigDecimal maxLimit) {
        validateMaxLimitCoherence(amount, maxLimit);
        validateBidRules(amount);

        BigDecimal effectiveLimit = resolveEffectiveLimit(amount, maxLimit);

        if (hasNoCurrentWinner()) {
            takeLead(bidder, amount, effectiveLimit);
            return;
        }

        if (isCurrentWinner(bidder)) {
            raiseCurrentWinnerLimit(amount, effectiveLimit);
            return;
        }

        resolveAutoBiddingWar(bidder, amount, effectiveLimit);
    }

    // -------------------------------------------------------------------------
    // State queries
    // -------------------------------------------------------------------------

    public void close() {
        if (this.status != AuctionStatus.OPEN) {
            return;
        }
        this.status = AuctionStatus.CLOSED;
    }

    public boolean isActive() {
        var now = LocalDateTime.now();
        return status == AuctionStatus.OPEN
                && now.isAfter(startTime)
                && now.isBefore(endTime);
    }

    // -------------------------------------------------------------------------
    // Private helpers — each does exactly one thing
    // -------------------------------------------------------------------------

    /**
     * Ensures {@code maxLimit}, when provided, is not lower than {@code amount}.
     * A limit below the bid amount is a contradictory instruction that would
     * silently produce wrong auto-bidding behaviour, so we fail fast here.
     */
    private void validateMaxLimitCoherence(BigDecimal amount, BigDecimal maxLimit) {
        if (maxLimit != null && amount.compareTo(maxLimit) > 0) {
            throw new IllegalArgumentException(
                    "Maximum limit (%s) cannot be lower than the bid amount (%s)."
                            .formatted(maxLimit, amount));
        }
    }

    /**
     * Enforces auction-level bid rules: the auction must be active and the
     * amount must strictly beat the current price.
     */
    private void validateBidRules(BigDecimal amount) {
        if (!isActive()) {
            throw new AuctionNotActiveException(this.id);
        }
        if (currentPrice != null && amount.compareTo(currentPrice) <= 0) {
            throw new BidTooLowException(currentPrice, amount);
        }
    }

    /**
     * Returns the effective max-limit for a bidder.
     * If {@code maxLimit} is null or equal to {@code amount}, the bid amount
     * itself is the ceiling (coherence already validated upstream).
     */
    private BigDecimal resolveEffectiveLimit(BigDecimal amount, BigDecimal maxLimit) {
        return (maxLimit != null && maxLimit.compareTo(amount) > 0) ? maxLimit : amount;
    }

    /** Returns true when no one has bid yet. */
    private boolean hasNoCurrentWinner() {
        return currentWinner == null || currentWinningLimit == null;
    }

    /** Returns true when {@code bidder} already holds the winning position. */
    private boolean isCurrentWinner(Customer bidder) {
        return currentWinner.getId().equals(bidder.getId());
    }

    /**
     * The current winner raises their own auto-limit and, if the explicit
     * bid beats the stored price, advances the current price too.
     */
    private void raiseCurrentWinnerLimit(BigDecimal amount, BigDecimal newLimit) {
        if (newLimit.compareTo(this.currentWinningLimit) > 0) {
            this.currentWinningLimit = newLimit;
        }
        if (amount.compareTo(this.currentPrice) > 0) {
            this.currentPrice = amount;
        }
    }

    /**
     * Resolves the competition between the current winner (defender) and a
     * new challenger, both using automatic limits.
     * <p>
     * Rules:
     * <ul>
     *   <li>Defender wins ties — their stored limit beats an equal challenger limit.</li>
     *   <li>Winner's price is set to the loser's effective limit + one step,
     *       capped at the winner's own limit.</li>
     *   <li>Price never falls below the challenger's explicit bid amount.</li>
     * </ul>
     */
    private void resolveAutoBiddingWar(Customer challenger, BigDecimal challengerBid,
                                       BigDecimal challengerLimit) {
        BigDecimal defenderLimit = this.currentWinningLimit;

        if (defenderLimit.compareTo(challengerLimit) >= 0) {
            // Defender holds — advance price to just above the challenger's ceiling.
            BigDecimal newPrice = challengerLimit.add(BID_STEP).min(defenderLimit);
            this.currentPrice = newPrice;
        } else {
            // Challenger wins — advance price to just above the defender's ceiling.
            BigDecimal newPrice = defenderLimit.add(BID_STEP)
                    .min(challengerLimit)
                    .max(challengerBid); // never drop below the explicit bid

            takeLead(challenger, newPrice, challengerLimit);
        }
    }

    /**
     * Unconditionally installs a new leader.
     *
     * @param bidder   the new winner
     * @param price    the price at which they take the lead
     * @param maxLimit their automatic ceiling
     */
    private void takeLead(Customer bidder, BigDecimal price, BigDecimal maxLimit) {
        this.currentPrice = price;
        this.currentWinner = bidder;
        this.currentWinningLimit = maxLimit;
    }
}