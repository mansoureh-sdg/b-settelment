package com.sporty.betsettlement.messaging.rocketmq;

import com.sporty.betsettlement.domain.BetSettlement;
import com.sporty.betsettlement.service.BetSettlementService;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Use case 5: consumes {@code bet-settlements} and settles the bets.
 * An exception thrown here makes RocketMQ redeliver the message later.
 */
@Component
@ConditionalOnProperty(name = "app.rocketmq.enabled", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(
        topic = "${app.rocketmq.topics.bet-settlements}",
        consumerGroup = "${app.rocketmq.consumer-group}")
public class BetSettlementRocketMqListener implements RocketMQListener<BetSettlement> {

    private static final Logger log = LoggerFactory.getLogger(BetSettlementRocketMqListener.class);

    private final BetSettlementService betSettlementService;

    public BetSettlementRocketMqListener(BetSettlementService betSettlementService) {
        this.betSettlementService = betSettlementService;
    }

    @Override
    public void onMessage(BetSettlement settlement) {
        log.info("Received settlement from RocketMQ {}", settlement);
        betSettlementService.settle(settlement);
    }
}
