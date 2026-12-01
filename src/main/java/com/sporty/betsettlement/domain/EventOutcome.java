package com.sporty.betsettlement.domain;

import java.util.Objects;

/**
 * The final result of a sports event. This is the payload published to the
 * {@code event-outcomes} Kafka topic.
 */
public record EventOutcome(Long eventId, String eventName, Long eventWinnerId) {

    public EventOutcome {
        Objects.requireNonNull(eventId, "eventId must not be null");
        Objects.requireNonNull(eventWinnerId, "eventWinnerId must not be null");
    }
}
