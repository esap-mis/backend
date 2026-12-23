package ru.javavlsu.kb.esap.outbox.entity

import java.time.Instant

/**
 * Контракт outbox-события 21.12.2026 thewyolar
 *
 * Copyright (c) 2026.
 */
interface OutboxEvent {
    var id: Long?
    var eventType: String
    var payload: String
    var status: OutboxStatus
    var retryCount: Int
    var availableAt: Instant
    var createdAt: Instant
    var updatedAt: Instant
}
