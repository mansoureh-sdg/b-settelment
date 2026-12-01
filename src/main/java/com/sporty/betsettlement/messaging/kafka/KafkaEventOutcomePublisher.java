package com.sporty.betsettlement.messaging.kafka;

import com.sporty.betsettlement.domain.EventOutcome;
import com.sporty.betsettlement.service.EventOutcomePublisher;
import com.sporty.betsettlement.service.PublishFailedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** Use case 1: publishes event outcomes to the {@code event-outcomes} topic. */
@Component
public class KafkaEventOutcomePublisher implements EventOutcomePublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaEventOutcomePublisher.class);
    private static final long SEND_TIMEOUT_SECONDS = 10;

    private final KafkaTemplate<String, EventOutcome> kafkaTemplate;
    private final String topic;

    public KafkaEventOutcomePublisher(KafkaTemplate<String, EventOutcome> kafkaTemplate,
                                      @Value("${app.kafka.topics.event-outcomes}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    /**
     * Sends synchronously so the API caller learns whether the outcome was accepted
     * by Kafka. The event ID is the record key, so all outcomes of one event land on
     * the same partition and keep their order.
     */
    @Override
    public void publish(EventOutcome outcome) {
        try {
            SendResult<String, EventOutcome> result = kafkaTemplate
                    .send(topic, String.valueOf(outcome.eventId()), outcome)
                    .get(SEND_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            log.info("Published outcome for event {} to {}-{}@{}", outcome.eventId(), topic,
                    result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new PublishFailedException("Interrupted while publishing event outcome", e);
        } catch (ExecutionException | TimeoutException | RuntimeException e) {
            throw new PublishFailedException("Could not publish event outcome to Kafka", e);
        }
    }
}
