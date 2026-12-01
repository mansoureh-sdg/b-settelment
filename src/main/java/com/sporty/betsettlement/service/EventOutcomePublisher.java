package com.sporty.betsettlement.service;

import com.sporty.betsettlement.domain.EventOutcome;

/** Outbound port for event outcomes (implemented with Kafka). */
public interface EventOutcomePublisher {

    void publish(EventOutcome outcome);
}
