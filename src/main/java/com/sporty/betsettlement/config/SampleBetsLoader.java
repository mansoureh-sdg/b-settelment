package com.sporty.betsettlement.config;

import com.sporty.betsettlement.service.BetService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Seeds the in-memory database with a few bets so the flow can be tried right away.
 * Event 1001 has 3 bets (winner 1 vs 2), event 1002 has 2 bets.
 */
@Component
@ConditionalOnProperty(name = "app.seed-sample-bets", havingValue = "true")
public class SampleBetsLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SampleBetsLoader.class);

    private final BetService betService;

    public SampleBetsLoader(BetService betService) {
        this.betService = betService;
    }

    @Override
    public void run(ApplicationArguments args) {
        // userId, eventId, marketId, predicted winnerId, amount
        betService.place(1L, 1001L, 1L, 1L, new BigDecimal("10.00"));
        betService.place(2L, 1001L, 1L, 2L, new BigDecimal("25.50"));
        betService.place(3L, 1001L, 1L, 1L, new BigDecimal("5.00"));
        betService.place(1L, 1002L, 2L, 7L, new BigDecimal("100.00"));
        betService.place(4L, 1002L, 2L, 8L, new BigDecimal("40.00"));
        log.info("Seeded 5 sample bets for events 1001 and 1002");
    }
}
