package com.sporty.betsettlement.api.dto;

import com.sporty.betsettlement.domain.EventOutcome;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PublishEventOutcomeRequest(
        @Schema(example = "1001") @NotNull @Positive Long eventId,
        @Schema(example = "Team A vs Team B") @NotBlank String eventName,
        @Schema(example = "1") @NotNull @Positive Long eventWinnerId) {

    public EventOutcome toDomain() {
        return new EventOutcome(eventId, eventName, eventWinnerId);
    }
}
