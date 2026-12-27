package ru.javavlsu.kb.esap.outbox;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.javavlsu.kb.esap.kafka.events.notifcations.NotificationEvent;
import ru.javavlsu.kb.esap.kafka.events.notifcations.PatientCreatedEvent;
import ru.javavlsu.kb.esap.outbox.config.OutboxProperties;
import ru.javavlsu.kb.esap.outbox.entity.OutboxStatus;
import ru.javavlsu.kb.esap.outbox.repository.OutboxEventRepository;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;

@Slf4j
@Service
@AllArgsConstructor
public class OutboxNotificationService {

    private final JsonMapper jsonMapper;
    private final OutboxProperties outboxProperties;
    private final OutboxEventRepository<OutboxEvent> outboxEventRepository;

    public void saveEventToOutbox(PatientCreatedEvent event) {
        final Instant now = Instant.now();
        final OutboxEvent outboxEvent = new OutboxEvent();
        outboxEvent.setEventType("welcome_email");
        outboxEvent.setPayload(jsonMapper.writeValueAsString(event));
        outboxEvent.setStatus(OutboxStatus.PENDING);
        outboxEvent.setRetryCount(0);
        outboxEvent.setAvailableAt(now);
        outboxEvent.setUpdatedAt(now);
        outboxEvent.setCreatedAt(now);
        outboxEventRepository.save(outboxEvent);
        log.info("Sending patient created event to Kafka. Topic: {}, Email: {}",
                outboxProperties.getKafka().getTopic(), event.getEmail());
    }

    public void saveEventToOutbox(NotificationEvent event) {
        final Instant now = Instant.now();
        final OutboxEvent outboxEvent = new OutboxEvent();
        outboxEvent.setEventType("push_notification");
        outboxEvent.setPayload(jsonMapper.writeValueAsString(event));
        outboxEvent.setStatus(OutboxStatus.PENDING);
        outboxEvent.setRetryCount(0);
        outboxEvent.setAvailableAt(now);
        outboxEvent.setUpdatedAt(now);
        outboxEvent.setCreatedAt(now);
        outboxEventRepository.save(outboxEvent);
        log.info("Send notification to user {id={}}", event.getUserId());
    }
}
