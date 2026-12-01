package com.sporty.betsettlement.messaging.kafka;

import com.sporty.betsettlement.domain.EventOutcome;
import com.sporty.betsettlement.service.BetMatchingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Use case 2: consumes the {@code event-outcomes} topic and hands each outcome to the matcher. */
@Component
public class EventOutcomeKafkaListener {

    private static final Logger log = LoggerFactory.getLogger(EventOutcomeKafkaListener.class);

    private final BetMatchingService betMatchingService;

    public EventOutcomeKafkaListener(BetMatchingService betMatchingService) {
        this.betMatchingService = betMatchingService;
    }

    @KafkaListener(topics = "${app.kafka.topics.event-outcomes}", groupId = "${app.kafka.consumer-group}")
    public void onEventOutcome(EventOutcome outcome) {
        log.info("Received event outcome {}", outcome);
        betMatchingService.handle(outcome);
    }
}
