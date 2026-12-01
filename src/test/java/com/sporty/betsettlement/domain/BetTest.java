package com.sporty.betsettlement.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BetTest {

    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");

    private Bet betOn(long winnerId) {
        return new Bet(1L, 100L, 10L, winnerId, new BigDecimal("10.00"));
    }

    @Test
    void newBetIsPending() {
        assertThat(betOn(1L).getStatus()).isEqualTo(BetStatus.PENDING);
        assertThat(betOn(1L).isSettled()).isFalse();
    }

    @Test
    void betWinsWhenPredictedWinnerWon() {
        assertThat(betOn(1L).resultFor(1L)).isEqualTo(BetStatus.WON);
    }

    @Test
    void betLosesWhenAnotherParticipantWon() {
        assertThat(betOn(1L).resultFor(2L)).isEqualTo(BetStatus.LOST);
    }

    @Test
    void settleRecordsResultAndTime() {
        Bet bet = betOn(1L);
        bet.settle(BetStatus.WON, NOW);
        assertThat(bet.getStatus()).isEqualTo(BetStatus.WON);
        assertThat(bet.getSettledAt()).isEqualTo(NOW);
        assertThat(bet.isSettled()).isTrue();
    }

    @Test
    void cannotSettleTwice() {
        Bet bet = betOn(1L);
        bet.settle(BetStatus.WON, NOW);
        assertThatThrownBy(() -> bet.settle(BetStatus.LOST, NOW)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void cannotSettleAsPending() {
        assertThatThrownBy(() -> betOn(1L).settle(BetStatus.PENDING, NOW))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNonPositiveAmount() {
        assertThatThrownBy(() -> new Bet(1L, 100L, 10L, 1L, BigDecimal.ZERO))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void settlementCannotBeBuiltFromAnotherEventsOutcome() {
        assertThatThrownBy(() -> BetSettlement.of(betOn(1L), new EventOutcome(999L, "Other", 1L)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
