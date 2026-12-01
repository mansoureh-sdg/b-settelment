package com.sporty.betsettlement.service;

import com.sporty.betsettlement.domain.Bet;
import com.sporty.betsettlement.domain.BetStatus;
import com.sporty.betsettlement.repository.BetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/** Places and queries bets, so the flow can be exercised and observed through the API. */
@Service
public class BetService {

    private final BetRepository betRepository;

    public BetService(BetRepository betRepository) {
        this.betRepository = betRepository;
    }

    @Transactional
    public Bet place(Long userId, Long eventId, Long eventMarketId, Long eventWinnerId, BigDecimal amount) {
        return betRepository.save(new Bet(userId, eventId, eventMarketId, eventWinnerId, amount));
    }

    @Transactional(readOnly = true)
    public Bet get(Long betId) {
        return betRepository.findById(betId).orElseThrow(() -> new BetNotFoundException(betId));
    }

    @Transactional(readOnly = true)
    public List<Bet> find(Long eventId, BetStatus status) {
        if (eventId != null && status != null) {
            return betRepository.findByEventIdAndStatus(eventId, status);
        }
        if (eventId != null) {
            return betRepository.findByEventId(eventId);
        }
        if (status != null) {
            return betRepository.findByStatus(status);
        }
        return betRepository.findAll();
    }
}
