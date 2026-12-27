package ru.javavlsu.kb.esap.outbox.publisher

import org.slf4j.LoggerFactory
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
    private val log = LoggerFactory.getLogger(javaClass)

    override fun publish(event: OutboxEvent) {
        try {
            kafkaTemplate.send(
                properties.kafka.topic, event.eventType, event.payload
            ).get(
                properties.kafka.timeoutMs,
                TimeUnit.SECONDS
            )
            log.debug("Kafka send succeeded: topic={}, key={}", properties.kafka.topic, event.eventType)
        } catch (ex: Exception) {
            log.error("Kafka send failed: topic={}, key={}", properties.kafka.topic, event.eventType, ex)
            throw IllegalStateException("Kafka publish failed", ex)
        }
    }
}