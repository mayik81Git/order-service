package com.mayik.order_service.infrastructure.adapter.out.messaging;

import com.mayik.order_service.infrastructure.adapter.out.persistence.entity.OutboxEventEntity;
import com.mayik.order_service.infrastructure.adapter.out.persistence.repository.OutboxEventJpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OutboxRelayWorker {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelayWorker.class);
    private static final int MAX_ATTEMPTS = 5;

    private final OutboxEventJpaRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topic;

    public OutboxRelayWorker(
            OutboxEventJpaRepository outboxRepository,
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${app.kafka.topics.order-created:order-created-events}") String topic
    ) {
        this.outboxRepository = Objects.requireNonNull(outboxRepository);
        this.kafkaTemplate = Objects.requireNonNull(kafkaTemplate);
        this.topic = topic;
    }

    @Scheduled(fixedDelayString = "${app.outbox.poll-delay-ms:2000}")
    @Transactional
    public void publishPendingEvents() {
        Instant now = Instant.now();
        List<OutboxEventEntity> pending = outboxRepository
                .findTop100ByStatusAndNextRetryAtLessThanEqualOrderByCreatedAtAsc("PENDING", now);

        for (OutboxEventEntity event : pending) {
            try {
                kafkaTemplate.send(topic, event.getAggregateId().toString(), event.getPayload()).get();
                event.markPublished(Instant.now());
                outboxRepository.save(event);
            } catch (Exception ex) {
                int nextAttempt = event.getAttempts() + 1;
                long backoffSeconds = Math.min(60L, (long) Math.pow(2, nextAttempt));
                Instant nextRetry = Instant.now().plusSeconds(backoffSeconds);

                if (nextAttempt >= MAX_ATTEMPTS) {
                    event.markDead(nextAttempt, nextRetry);
                } else {
                    event.markRetry(nextAttempt, nextRetry);
                }
                outboxRepository.save(event);
                log.warn("Failed to publish outbox event id={} attempt={}", event.getId(), nextAttempt, ex);
            }
        }
    }
}
