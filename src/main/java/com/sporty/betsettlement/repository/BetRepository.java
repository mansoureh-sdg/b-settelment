package com.sporty.betsettlement.repository;

import com.sporty.betsettlement.domain.Bet;
import com.sporty.betsettlement.domain.BetStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BetRepository extends JpaRepository<Bet, Long> {

    List<Bet> findByEventIdAndStatus(Long eventId, BetStatus status);

    List<Bet> findByEventId(Long eventId);

    List<Bet> findByStatus(BetStatus status);
}
