package com.sporty.betsettlement.service;

import com.sporty.betsettlement.domain.Bet;
import com.sporty.betsettlement.domain.BetSettlement;
import com.sporty.betsettlement.domain.BetStatus;
import com.sporty.betsettlement.domain.EventOutcome;
import com.sporty.betsettlement.repository.BetRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

class BetMatchingServiceTest {

    private final BetRepository repository = mock(BetRepository.class);
    private final BetSettlementPublisher publisher = mock(BetSettlementPublisher.class);
    private final BetMatchingService service = new BetMatchingService(repository, publisher);

    @Test
    void publishesOneSettlementPerPendingBetWithTheRightResult() {
        Bet winner = new Bet(1L, 100L, 10L, 7L, new BigDecimal("10"));
        Bet loser = new Bet(2L, 100L, 10L, 8L, new BigDecimal("20"));
        when(repository.findByEventIdAndStatus(100L, BetStatus.PENDING)).thenReturn(List.of(winner, loser));

        service.handle(new EventOutcome(100L, "Final", 7L));

        ArgumentCaptor<BetSettlement> captor = ArgumentCaptor.forClass(BetSettlement.class);
        verify(publisher, times(2)).publish(captor.capture());
        assertThat(captor.getAllValues())
                .extracting(BetSettlement::userId, BetSettlement::result, BetSettlement::actualWinnerId)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple(1L, BetStatus.WON, 7L),
                        org.assertj.core.groups.Tuple.tuple(2L, BetStatus.LOST, 7L));
    }

    @Test
    void publishesNothingWhenNoPendingBets() {
        when(repository.findByEventIdAndStatus(100L, BetStatus.PENDING)).thenReturn(List.of());

        assertThat(service.handle(new EventOutcome(100L, "Final", 7L))).isEmpty();
        verify(publisher, never()).publish(any());
    }
}
