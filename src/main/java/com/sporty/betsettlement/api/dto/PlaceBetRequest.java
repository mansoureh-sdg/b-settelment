package com.sporty.betsettlement.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PlaceBetRequest(
        @Schema(example = "42") @NotNull @Positive Long userId,
        @Schema(example = "1001") @NotNull @Positive Long eventId,
        @Schema(example = "1") @NotNull @Positive Long eventMarketId,
        @Schema(example = "1", description = "The participant the user bets on")
        @NotNull @Positive Long eventWinnerId,
        @Schema(example = "15.00") @NotNull @Positive @Digits(integer = 17, fraction = 2) BigDecimal amount) {
}
