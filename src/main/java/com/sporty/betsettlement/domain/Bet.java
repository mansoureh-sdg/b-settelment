package com.sporty.betsettlement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * A user's wager that a given participant ({@link #eventWinnerId}) wins an event market.
 * <p>
 * The entity owns its lifecycle rules: it can only be settled once, and it decides
 * by itself whether it won or lost given the actual winner.
 */
@Entity
@Table(name = "bets", indexes = @Index(name = "idx_bets_event_status", columnList = "eventId,status"))
public class Bet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long eventId;

    @Column(nullable = false)
    private Long eventMarketId;

    /** The participant the user bet on. */
    @Column(nullable = false)
    private Long eventWinnerId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private BetStatus status;

    private Instant settledAt;

    /** Optimistic locking: guards against two consumers settling the same bet concurrently. */
    @Version
    private long version;

    protected Bet() {
        // for JPA
    }

    public Bet(Long userId, Long eventId, Long eventMarketId, Long eventWinnerId, BigDecimal amount) {
        this.userId = Objects.requireNonNull(userId, "userId");
        this.eventId = Objects.requireNonNull(eventId, "eventId");
        this.eventMarketId = Objects.requireNonNull(eventMarketId, "eventMarketId");
        this.eventWinnerId = Objects.requireNonNull(eventWinnerId, "eventWinnerId");
        this.amount = Objects.requireNonNull(amount, "amount");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        this.status = BetStatus.PENDING;
    }

    /** The status this bet would get if the given participant won the event. */
    public BetStatus resultFor(Long actualWinnerId) {
        return eventWinnerId.equals(actualWinnerId) ? BetStatus.WON : BetStatus.LOST;
    }

    public void settle(BetStatus result, Instant settledAt) {
        if (!result.isFinal()) {
            throw new IllegalArgumentException("A bet can only be settled as WON or LOST");
        }
        if (isSettled()) {
            throw new IllegalStateException("Bet " + id + " is already settled as " + status);
        }
        this.status = result;
        this.settledAt = Objects.requireNonNull(settledAt, "settledAt");
    }

    public boolean isSettled() {
        return status.isFinal();
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getEventId() {
        return eventId;
    }

    public Long getEventMarketId() {
        return eventMarketId;
    }

    public Long getEventWinnerId() {
        return eventWinnerId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BetStatus getStatus() {
        return status;
    }

    public Instant getSettledAt() {
        return settledAt;
    }
}
