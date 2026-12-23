package ru.javavlsu.kb.esap.outbox.config

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.validation.annotation.Validated
import java.time.Duration

/**
 * OutboxProperties 23.12.2026 thewyolar
 * Copyright (c) 2026.
 */
@Validated
@ConfigurationProperties(prefix = "outbox")
data class OutboxProperties(
    @Valid
    val table: OutboxTableProperties = OutboxTableProperties(),
    @NotNull
    val pollIntervalMs: Duration = Duration.ofMillis(5000),
    @NotBlank
    val topic: String = "undefined"
) {
    data class OutboxTableProperties(
        @NotBlank
        val name: String = "undefined"
    )
}