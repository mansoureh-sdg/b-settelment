package com.sporty.betsettlement.service;

import com.sporty.betsettlement.domain.Bet;
import com.sporty.betsettlement.domain.BetSettlement;
import com.sporty.betsettlement.domain.BetStatus;
import com.sporty.betsettlement.domain.EventOutcome;
import com.sporty.betsettlement.repository.BetRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Use case 3 + 4: finds the pending bets for an event and emits one settlement
 * instruction per bet.
 */
@Service
public class BetMatchingService {

    private static final Logger log = LoggerFactory.getLogger(BetMatchingService.class);

    private final BetRepository betRepository;
    private final BetSettlementPublisher settlementPublisher;

    public BetMatchingService(BetRepository betRepository, BetSettlementPublisher settlementPublisher) {
        this.betRepository = betRepository;
        this.settlementPublisher = settlementPublisher;
    }

    /**
     * Deliberately not transactional: publishing to a broker is not part of a DB
     * transaction, and keeping a transaction open while sending would only hold
     * resources longer.
     *
     * @return the settlement instructions that were published
     */
    public List<BetSettlement> handle(EventOutcome outcome) {
        List<Bet> pendingBets = betRepository.findByEventIdAndStatus(outcome.eventId(), BetStatus.PENDING);
        log.info("Event outcome for event {} ('{}'), winner {}: {} pending bet(s) to settle",
                outcome.eventId(), outcome.eventName(), outcome.eventWinnerId(), pendingBets.size());

        List<BetSettlement> settlements = pendingBets.stream()
                .map(bet -> BetSettlement.of(bet, outcome))
                .toList();
        settlements.forEach(settlementPublisher::publish);
        return settlements;
    }
}
