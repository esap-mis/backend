package ru.javavlsu.kb.esap.outbox.publisher

import ru.javavlsu.kb.esap.outbox.entity.OutboxEvent

/**
 * OutboxPublisher 20.12.2026 thewyolar
 * Copyright (c) 2026.
 */
interface OutboxPublisher {

    fun publish(outboxEvent: OutboxEvent)
}