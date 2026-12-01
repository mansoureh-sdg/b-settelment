package com.sporty.betsettlement.service;

import com.sporty.betsettlement.domain.Bet;
import com.sporty.betsettlement.domain.BetSettlement;
import com.sporty.betsettlement.domain.BetStatus;
import com.sporty.betsettlement.domain.EventOutcome;
import com.sporty.betsettlement.repository.BetRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BetSettlementServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");

    private final BetRepository repository = mock(BetRepository.class);
    private final BetSettlementService service =
            new BetSettlementService(repository, Clock.fixed(NOW, ZoneOffset.UTC));

    private final Bet bet = new Bet(1L, 100L, 10L, 7L, new BigDecimal("10"));
    private final BetSettlement settlement = BetSettlement.of(bet, new EventOutcome(100L, "Final", 7L));

    @Test
    void settlesPendingBet() {
        when(repository.findById(settlement.betId())).thenReturn(Optional.of(bet));

        assertThat(service.settle(settlement)).contains(bet);
        assertThat(bet.getStatus()).isEqualTo(BetStatus.WON);
        assertThat(bet.getSettledAt()).isEqualTo(NOW);
    }

    @Test
    void duplicateSettlementIsSkipped() {
        when(repository.findById(settlement.betId())).thenReturn(Optional.of(bet));
        service.settle(settlement);

        assertThat(service.settle(settlement)).isEmpty();
        assertThat(bet.getStatus()).isEqualTo(BetStatus.WON);
    }

    @Test
    void unknownBetIsIgnored() {
        when(repository.findById(settlement.betId())).thenReturn(Optional.empty());

        assertThat(service.settle(settlement)).isEmpty();
    }
}
