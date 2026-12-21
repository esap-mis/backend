package ru.javavlsu.kb.esap.outbox.publisher

import org.springframework.beans.factory.annotation.Value
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component
import ru.javavlsu.kb.esap.outbox.entity.OutboxEvent
import java.util.concurrent.TimeUnit

/**
 * KafkaOutboxPublisher 21.12.2026 thewyolar
 * Copyright (c) 2026.
 */
@Component
class KafkaOutboxPublisher(
    @Value("{app.outbox.topic}")
    val topic: String,
    val kafkaTemplate: KafkaTemplate<String, String>,
) : OutboxPublisher {

    override fun publish(outboxEvent: OutboxEvent) {
        try {
            kafkaTemplate.send(topic, outboxEvent.eventType, outboxEvent.payload)
                .get(3, TimeUnit.SECONDS)
        } catch (ex: Exception) {
            throw IllegalStateException("Kafka publish failed", ex)
        }
    }
}