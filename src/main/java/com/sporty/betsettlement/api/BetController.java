package com.sporty.betsettlement.api;

import com.sporty.betsettlement.api.dto.BetResponse;
import com.sporty.betsettlement.api.dto.PlaceBetRequest;
import com.sporty.betsettlement.domain.BetStatus;
import com.sporty.betsettlement.service.BetService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Supporting endpoints: place bets and watch them get settled. */
@RestController
@RequestMapping("/api/v1/bets")
public class BetController {

    private final BetService betService;

    public BetController(BetService betService) {
        this.betService = betService;
    }

    @Operation(summary = "Place a bet (stored as PENDING)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BetResponse place(@Valid @RequestBody PlaceBetRequest request) {
        return BetResponse.from(betService.place(request.userId(), request.eventId(),
                request.eventMarketId(), request.eventWinnerId(), request.amount()));
    }

    @Operation(summary = "List bets, optionally filtered by event and/or status")
    @GetMapping
    public List<BetResponse> list(@RequestParam(required = false) Long eventId,
                                  @RequestParam(required = false) BetStatus status) {
        return betService.find(eventId, status).stream().map(BetResponse::from).toList();
    }

    @Operation(summary = "Get one bet")
    @GetMapping("/{betId}")
    public BetResponse get(@PathVariable Long betId) {
        return BetResponse.from(betService.get(betId));
    }
}
