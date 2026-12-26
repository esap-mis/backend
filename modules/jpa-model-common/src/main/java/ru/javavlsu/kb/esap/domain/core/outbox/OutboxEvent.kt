package ru.javavlsu.kb.esap.domain.core.outbox

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import ru.javavlsu.kb.esap.outbox.entity.OutboxEvent
import ru.javavlsu.kb.esap.outbox.entity.OutboxStatus
import java.time.Instant

/**
 * OutboxEvent 20.12.2026 thewyolar
 * Copyright (c) 2026.
 */
@Entity
@Table(name = "outbox_events")
class OutboxEvent(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    override var id: Long? = null,

    @Column(nullable = false)
    override var eventType: String,

    @Column(nullable = false)
    override var payload: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    override var status: OutboxStatus,

    @Column(nullable = false)
    override var retryCount: Int,

    @Column(nullable = false)
    override var availableAt: Instant,

    @Column(nullable = false)
    override var createdAt: Instant,

    @Column(nullable = false)
    override var updatedAt: Instant
) : OutboxEvent