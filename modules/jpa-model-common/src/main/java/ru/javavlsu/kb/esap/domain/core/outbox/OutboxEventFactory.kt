package ru.javavlsu.kb.esap.domain.core.outbox

import org.springframework.stereotype.Component
import ru.javavlsu.kb.esap.outbox.entity.OutboxEvent
import ru.javavlsu.kb.esap.outbox.entity.OutboxStatus
import ru.javavlsu.kb.esap.outbox.factory.OutboxEventFactory
import java.time.Instant

/**
 * OutboxEventFactory 23.12.2026 thewyolar
 * Copyright (c) 2026.
 */
@Component
class OutboxEventFactory : OutboxEventFactory {
    override fun create(
        id: Long?,
        eventType: String,
        payload: String,
        status: OutboxStatus,
        retryCount: Int,
        availableAt: Instant,
        createdAt: Instant,
        updatedAt: Instant
    ): OutboxEvent = OutboxEvent(
        id = id,
        eventType = eventType,
        payload = payload,
        status = status,
        retryCount = retryCount,
        availableAt = availableAt,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}