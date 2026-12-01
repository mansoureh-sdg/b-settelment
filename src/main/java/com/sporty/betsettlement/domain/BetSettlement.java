package com.sporty.betsettlement.domain;

import java.math.BigDecimal;

/**
 * Instruction to settle one bet. This is the payload sent to the
 * {@code bet-settlements} RocketMQ topic.
 *
 * @param result WON or LOST, decided when the outcome was matched against the bet
 */
public record BetSettlement(
        Long betId,
        Long userId,
        Long eventId,
        Long eventMarketId,
        Long predictedWinnerId,
        Long actualWinnerId,
        BigDecimal amount,
        BetStatus result) {

    public static BetSettlement of(Bet bet, EventOutcome outcome) {
        if (!bet.getEventId().equals(outcome.eventId())) {
            throw new IllegalArgumentException(
                    "Outcome for event " + outcome.eventId() + " does not apply to bet " + bet.getId());
        }
        return new BetSettlement(
                bet.getId(),
                bet.getUserId(),
                bet.getEventId(),
                bet.getEventMarketId(),
                bet.getEventWinnerId(),
                outcome.eventWinnerId(),
                bet.getAmount(),
                bet.resultFor(outcome.eventWinnerId()));
    }
}
