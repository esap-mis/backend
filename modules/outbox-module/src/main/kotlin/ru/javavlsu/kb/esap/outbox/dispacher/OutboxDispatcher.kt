package ru.javavlsu.kb.esap.outbox.dispacher

import jakarta.transaction.Transactional
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import ru.javavlsu.kb.esap.outbox.entity.OutboxEvent
import ru.javavlsu.kb.esap.outbox.entity.OutboxStatus
import ru.javavlsu.kb.esap.outbox.publisher.OutboxPublisher
import ru.javavlsu.kb.esap.outbox.repository.OutboxEventRepository
import java.time.Duration
import java.time.Instant

/**
 * OutboxDispatcher 21.12.2026 thewyolar
 * Copyright (c) 2026.
 */
@Component
class OutboxDispatcher(
    private val publisher: OutboxPublisher,
    private val repository: OutboxEventRepository<OutboxEvent>,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional
    @Scheduled(fixedDelayString = "\${outbox.poll-interval-ms:5000}")
    fun dispatch() {
        val events = repository.findPending()
        events.forEach { event ->
            try {
                publisher.publish(event)
                markAsSent(event)
            } catch (e: Exception) {
                markAsFailed(event, e)
            }
        }
    }

    private fun markAsSent(event: OutboxEvent) {
        event.status = OutboxStatus.SENT
        event.updatedAt = Instant.now()
        repository.save(event)
    }

    private fun markAsFailed(event: OutboxEvent, ex: Exception) {
        val nextRetry = event.retryCount + 1
        val backoff = retryBackoff(nextRetry)
        event.retryCount = nextRetry
        event.status = OutboxStatus.FAILED
        event.availableAt = Instant.now().plus(backoff)
        event.updatedAt = Instant.now()
        repository.save(event)
        log.warn("Outbox publish failed id={}, retry in {}s", event.id, backoff.toSeconds(), ex)
    }

    private fun retryBackoff(retryCount: Int): Duration {
        return if (retryCount <= 3) {
            Duration.ofSeconds(15)
        } else if (retryCount <= 6) {
            Duration.ofMinutes(1)
        } else if (retryCount <= 10) {
            Duration.ofMinutes(5)
        } else if (retryCount <= 15) {
            Duration.ofMinutes(15)
        } else Duration.ofHours(1)
    }
}