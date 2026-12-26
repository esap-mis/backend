package ru.javavlsu.kb.esap.outbox.publisher

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component
import ru.javavlsu.kb.esap.outbox.config.OutboxProperties
import ru.javavlsu.kb.esap.outbox.entity.OutboxEvent
import java.util.concurrent.TimeUnit

/**
 * KafkaOutboxPublisher 21.12.2026 thewyolar
 * Copyright (c) 2026.
 */
@Component
@ConditionalOnProperty(name = ["outbox.kafka.enabled"], havingValue = "true")
@ConditionalOnClass(KafkaTemplate::class)
class KafkaOutboxPublisher(
    val properties: OutboxProperties,
    val kafkaTemplate: KafkaTemplate<String, String>,
) : OutboxPublisher {

    override fun publish(outboxEvent: OutboxEvent) {
        try {
            kafkaTemplate.send(
                properties.kafka.topic, outboxEvent.eventType, outboxEvent.payload
            ).get(3, TimeUnit.SECONDS)
        } catch (ex: Exception) {
            throw IllegalStateException("Kafka publish failed", ex)
        }
    }
}