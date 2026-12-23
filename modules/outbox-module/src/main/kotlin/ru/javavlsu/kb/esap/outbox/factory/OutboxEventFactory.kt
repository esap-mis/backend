package ru.javavlsu.kb.esap.outbox.factory

import ru.javavlsu.kb.esap.outbox.entity.OutboxEvent
import ru.javavlsu.kb.esap.outbox.entity.OutboxStatus
import java.time.Instant

/**
 * Фабрика для создания конкретных экземпляров OutboxEvent 23.12.2026 thewyolar
 * Copyright (c) 2026.
 */
interface OutboxEventFactory {
    fun create(
        id: Long?,
        eventType: String,
        payload: String,
        status: OutboxStatus,
        retryCount: Int,
        availableAt: Instant,
        createdAt: Instant,
        updatedAt: Instant
    ): OutboxEvent
}