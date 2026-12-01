package com.sporty.betsettlement.domain;

public enum BetStatus {
    /** Placed, waiting for the event outcome. */
    PENDING,
    /** Settled: the predicted winner won. */
    WON,
    /** Settled: the predicted winner did not win. */
    LOST;

    public boolean isFinal() {
        return this != PENDING;
    }
}
