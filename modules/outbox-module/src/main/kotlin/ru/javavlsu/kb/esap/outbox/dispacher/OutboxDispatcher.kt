package ru.javavlsu.kb.esap.outbox.dispacher

import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionTemplate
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
    private val transactionTemplate: TransactionTemplate
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Scheduled(fixedDelayString = $$"${outbox.poll-interval-ms:5000}")
    fun dispatch() {
        val events = transactionTemplate.execute {
            repository.findPending()
        }
        if (events.isEmpty()) {
            log.debug("Outbox poll: no pending events")
            return
        }
        log.info("Outbox poll: found {} pending events", events.size)

        events.forEach { event ->
            try {
                publisher.publish(event)
                markAsSent(event)
                log.info(
                    "Outbox event published successfully: id={}, type={}, payloadLength={}",
                    event.id, event.eventType, event.payload.length
                )
            } catch (e: Exception) {
                markAsFailed(event, e)
                log.error(
                    "Outbox event publish failed: id={}, type={}, retryCount={}",
                    event.id, event.eventType, event.retryCount, e
                )
            }
        }
    }

    @Transactional
    fun markAsSent(event: OutboxEvent) {
        event.status = OutboxStatus.SENT
        event.updatedAt = Instant.now()
        repository.update(event)
    }

    @Transactional
    fun markAsFailed(event: OutboxEvent, ex: Exception) {
        val nextRetry = event.retryCount + 1
        val backoff = retryBackoff(nextRetry)
        event.retryCount = nextRetry
        event.status = OutboxStatus.FAILED
        event.availableAt = Instant.now().plus(backoff)
        event.updatedAt = Instant.now()
        repository.update(event)
        log.warn(
            "Outbox event marked as FAILED: id={}, type={}, retryCount={}, nextRetryAt={}",
            event.id, event.eventType, nextRetry, event.availableAt
        )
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