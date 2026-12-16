package ru.javavlsu.kb.esap.kafka.events.notifcations

/**
 * NotificationEvent 23.07.2026 thewyolar
 * Copyright (c) 2026.
 */
data class NotificationEvent(
    val userId: Long,
    val title: String,
    val body: String
)