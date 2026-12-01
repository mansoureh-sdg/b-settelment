package com.sporty.betsettlement.service;

import com.sporty.betsettlement.domain.Bet;
import com.sporty.betsettlement.domain.BetSettlement;
import com.sporty.betsettlement.repository.BetRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

/**
 * Use case 5: applies a settlement instruction to a bet.
 * <p>
 * Message brokers deliver at-least-once, so this is idempotent: a bet that is
 * already settled is skipped instead of failing (which would cause endless redelivery).
 */
@Service
public class BetSettlementService {

    private static final Logger log = LoggerFactory.getLogger(BetSettlementService.class);

    private final BetRepository betRepository;
    private final Clock clock;

    public BetSettlementService(BetRepository betRepository, Clock clock) {
        this.betRepository = betRepository;
        this.clock = clock;
    }

    /**
     * @return the settled bet, or empty if the bet does not exist or was already settled
     */
    @Transactional
    public Optional<Bet> settle(BetSettlement settlement) {
        Optional<Bet> found = betRepository.findById(settlement.betId());
        if (found.isEmpty()) {
            log.warn("Ignoring settlement for unknown bet {}", settlement.betId());
            return Optional.empty();
        }
        Bet bet = found.get();
        if (bet.isSettled()) {
            log.info("Bet {} is already settled as {}, skipping duplicate settlement", bet.getId(), bet.getStatus());
            return Optional.empty();
        }
        bet.settle(settlement.result(), Instant.now(clock));
        log.info("Settled bet {} for user {} as {} (amount {})",
                bet.getId(), bet.getUserId(), bet.getStatus(), bet.getAmount());
        return Optional.of(bet);
    }
}
