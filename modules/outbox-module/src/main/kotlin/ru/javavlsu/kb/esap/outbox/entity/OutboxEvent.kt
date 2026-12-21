package ru.javavlsu.kb.esap.outbox.entity

import java.time.Instant

/**
 * Контракт outbox-события 21.12.2026 thewyolar
 *
 * Copyright (c) 2026.
 */
interface OutboxEvent {
    val id: Long?
    val eventType: String
    val payload: String
    var status: OutboxStatus
    var retryCount: Int
    var availableAt: Instant
    val createdAt: Instant
    var updatedAt: Instant
}
