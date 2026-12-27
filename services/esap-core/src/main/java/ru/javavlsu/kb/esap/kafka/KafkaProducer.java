package ru.javavlsu.kb.esap.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import ru.javavlsu.kb.esap.kafka.events.notifcations.NotificationEvent;
import ru.javavlsu.kb.esap.kafka.events.notifcations.PatientCreatedEvent;

@Slf4j
@Component
public class KafkaProducer {

    @Value("${notification.kafka.topic.welcome-email}")
    private String welcomeEmailTopic;
    @Value("${notification.kafka.topic.push-notification}")
    private String pushNotificationTopic;
    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    public KafkaProducer(ObjectMapper objectMapper, KafkaTemplate<String, String> kafkaTemplate) {
        this.objectMapper = objectMapper;
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendPatientCreatedEvent(PatientCreatedEvent patientCreatedEvent) throws JsonProcessingException {
        kafkaTemplate.send(
                welcomeEmailTopic,
                patientCreatedEvent.getEmail(),
                objectMapper.writeValueAsString(patientCreatedEvent)
        );
        log.info("Sending patient created event to Kafka. Topic: {}, Email: {}",
                welcomeEmailTopic, patientCreatedEvent.getEmail());
    }

    public void sendNotificationEvent(NotificationEvent notificationEvent) throws JsonProcessingException {
        kafkaTemplate.send(
                pushNotificationTopic,
                String.valueOf(notificationEvent.getUserId()),
                objectMapper.writeValueAsString(notificationEvent)
        );
        log.info("Send notification to user {id={}}", notificationEvent.getUserId());
    }
}
