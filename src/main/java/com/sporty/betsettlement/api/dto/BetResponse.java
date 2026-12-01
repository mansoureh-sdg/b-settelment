package com.sporty.betsettlement.api.dto;

import com.sporty.betsettlement.domain.Bet;
import com.sporty.betsettlement.domain.BetStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record BetResponse(
        Long betId,
        Long userId,
        Long eventId,
        Long eventMarketId,
        Long eventWinnerId,
        BigDecimal amount,
        BetStatus status,
        Instant settledAt) {

    public static BetResponse from(Bet bet) {
        return new BetResponse(bet.getId(), bet.getUserId(), bet.getEventId(), bet.getEventMarketId(),
                bet.getEventWinnerId(), bet.getAmount(), bet.getStatus(), bet.getSettledAt());
    }
}
