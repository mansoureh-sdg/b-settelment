package com.sporty.betsettlement.messaging.rocketmq;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sporty.betsettlement.domain.BetSettlement;
import com.sporty.betsettlement.service.BetSettlementPublisher;
import com.sporty.betsettlement.service.BetSettlementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Mock RocketMQ producer, active when {@code app.rocketmq.enabled=false}
 * (the {@code mock-rocketmq} profile).
 * <p>
 * As the assignment allows, it logs the payload instead of sending it. It then hands the
 * settlement straight to {@link BetSettlementService}, standing in for the RocketMQ consumer,
 * so the whole flow still ends with settled bets.
 */
@Component
@ConditionalOnProperty(name = "app.rocketmq.enabled", havingValue = "false")
public class InProcessBetSettlementPublisher implements BetSettlementPublisher {

    private static final Logger log = LoggerFactory.getLogger(InProcessBetSettlementPublisher.class);

    private final BetSettlementService betSettlementService;
    private final ObjectMapper objectMapper;

    public InProcessBetSettlementPublisher(BetSettlementService betSettlementService, ObjectMapper objectMapper) {
        this.betSettlementService = betSettlementService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void publish(BetSettlement settlement) {
        log.info("[MOCK RocketMQ] bet-settlements payload: {}", toJson(settlement));
        betSettlementService.settle(settlement);
    }

    private String toJson(BetSettlement settlement) {
        try {
            return objectMapper.writeValueAsString(settlement);
        } catch (JsonProcessingException e) {
            return settlement.toString();
        }
    }
}
