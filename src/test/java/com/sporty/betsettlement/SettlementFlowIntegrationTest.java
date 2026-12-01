package com.sporty.betsettlement;

import com.sporty.betsettlement.domain.Bet;
import com.sporty.betsettlement.domain.BetStatus;
import com.sporty.betsettlement.repository.BetRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Full flow through a real (embedded) Kafka broker: API -> event-outcomes topic -> consumer
 * -> matching -> settlement. RocketMQ is replaced by the in-process mock publisher.
 */
@SpringBootTest(properties = {
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "app.seed-sample-bets=false"
})
@EmbeddedKafka(partitions = 1, topics = "event-outcomes")
@ActiveProfiles("mock-rocketmq")
@AutoConfigureMockMvc
class SettlementFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BetRepository betRepository;

    @Test
    void publishedOutcomeSettlesMatchingBetsOnly() throws Exception {
        Bet winning = betRepository.save(new Bet(1L, 500L, 1L, 11L, new BigDecimal("10.00")));
        Bet losing = betRepository.save(new Bet(2L, 500L, 1L, 12L, new BigDecimal("20.00")));
        Bet otherEvent = betRepository.save(new Bet(3L, 501L, 1L, 11L, new BigDecimal("30.00")));

        mockMvc.perform(post("/api/v1/event-outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"eventId": 500, "eventName": "Team A vs Team B", "eventWinnerId": 11}
                                """))
                .andExpect(status().isAccepted());

        await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
            assertThat(statusOf(winning)).isEqualTo(BetStatus.WON);
            assertThat(statusOf(losing)).isEqualTo(BetStatus.LOST);
        });
        assertThat(statusOf(otherEvent)).isEqualTo(BetStatus.PENDING);
    }

    @Test
    void invalidOutcomeIsRejected() throws Exception {
        mockMvc.perform(post("/api/v1/event-outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"eventName": "missing ids"}
                                """))
                .andExpect(status().isBadRequest());
    }

    private BetStatus statusOf(Bet bet) {
        return betRepository.findById(bet.getId()).orElseThrow().getStatus();
    }
}
