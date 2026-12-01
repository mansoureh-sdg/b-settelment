package com.sporty.betsettlement.api;

import com.sporty.betsettlement.api.dto.PublishEventOutcomeRequest;
import com.sporty.betsettlement.domain.EventOutcome;
import com.sporty.betsettlement.service.EventOutcomePublisher;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/event-outcomes")
public class EventOutcomeController {

    private final EventOutcomePublisher eventOutcomePublisher;

    public EventOutcomeController(EventOutcomePublisher eventOutcomePublisher) {
        this.eventOutcomePublisher = eventOutcomePublisher;
    }

    /**
     * Returns 202 Accepted: the outcome is durably in Kafka, but bets are settled
     * asynchronously afterwards.
     */
    @Operation(summary = "Publish a sports event outcome to the event-outcomes Kafka topic")
    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public EventOutcome publish(@Valid @RequestBody PublishEventOutcomeRequest request) {
        EventOutcome outcome = request.toDomain();
        eventOutcomePublisher.publish(outcome);
        return outcome;
    }
}
