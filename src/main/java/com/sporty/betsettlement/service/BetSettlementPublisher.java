package com.sporty.betsettlement.service;

import com.sporty.betsettlement.domain.BetSettlement;

/**
 * Outbound port for settlement instructions. The default implementation sends to
 * RocketMQ; a logging/in-process implementation is used when RocketMQ is disabled.
 */
public interface BetSettlementPublisher {

    void publish(BetSettlement settlement);
}
