package com.sporty.betsettlement.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConfig {

    private static final Logger log = LoggerFactory.getLogger(KafkaConfig.class);

    /** Created on startup by Spring's KafkaAdmin if it does not exist yet. */
    @Bean
    public NewTopic eventOutcomesTopic(@Value("${app.kafka.topics.event-outcomes}") String topic) {
        return TopicBuilder.name(topic).partitions(3).replicas(1).build();
    }

    /**
     * Retry a failing record 3 times, 1s apart, then log and skip it so one bad record
     * cannot block the partition. Deserialization errors are not retried.
     * (In production the record would go to a dead-letter topic instead.)
     */
    @Bean
    public DefaultErrorHandler kafkaErrorHandler() {
        return new DefaultErrorHandler(
                (record, ex) -> log.error("Giving up on record {} from {}-{}@{}",
                        record.value(), record.topic(), record.partition(), record.offset(), ex),
                new FixedBackOff(1000L, 3));
    }
}
