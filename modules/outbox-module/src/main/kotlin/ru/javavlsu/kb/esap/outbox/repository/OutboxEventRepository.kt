package ru.javavlsu.kb.esap.outbox.repository

import ru.javavlsu.kb.esap.outbox.entity.OutboxEvent

/**
 * OutboxRepository 21.12.2026 thewyolar
 * Copyright (c) 2026.
 */
interface OutboxEventRepository<T : OutboxEvent> {
    fun save(event: T): T
    fun update(event: T): T
    fun findPending(): List<T>
}

