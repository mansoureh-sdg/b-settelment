package com.sporty.betsettlement.messaging.rocketmq;

import com.sporty.betsettlement.domain.BetSettlement;
import com.sporty.betsettlement.service.BetSettlementPublisher;
import com.sporty.betsettlement.service.PublishFailedException;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.client.producer.SendStatus;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.apache.rocketmq.spring.support.RocketMQHeaders;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

/** Use case 4: sends settlement instructions to the {@code bet-settlements} RocketMQ topic. */
@Component
@ConditionalOnProperty(name = "app.rocketmq.enabled", havingValue = "true", matchIfMissing = true)
public class RocketMqBetSettlementPublisher implements BetSettlementPublisher {

    private static final Logger log = LoggerFactory.getLogger(RocketMqBetSettlementPublisher.class);

    private final RocketMQTemplate rocketMQTemplate;
    private final String topic;

    public RocketMqBetSettlementPublisher(RocketMQTemplate rocketMQTemplate,
                                          @Value("${app.rocketmq.topics.bet-settlements}") String topic) {
        this.rocketMQTemplate = rocketMQTemplate;
        this.topic = topic;
    }

    @Override
    public void publish(BetSettlement settlement) {
        var message = MessageBuilder.withPayload(settlement)
                // message key = bet ID, so a settlement can be looked up in the RocketMQ console
                .setHeader(RocketMQHeaders.KEYS, String.valueOf(settlement.betId()))
                .build();
        SendResult result;
        try {
            result = rocketMQTemplate.syncSend(topic, message);
        } catch (RuntimeException e) {
            throw new PublishFailedException("Could not send settlement for bet " + settlement.betId(), e);
        }
        if (result.getSendStatus() != SendStatus.SEND_OK) {
            throw new PublishFailedException(
                    "RocketMQ returned " + result.getSendStatus() + " for bet " + settlement.betId(), null);
        }
        log.info("Sent settlement for bet {} ({}) to RocketMQ, msgId {}",
                settlement.betId(), settlement.result(), result.getMsgId());
    }
}
