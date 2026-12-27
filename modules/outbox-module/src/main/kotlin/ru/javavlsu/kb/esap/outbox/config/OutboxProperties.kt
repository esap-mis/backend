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
    @Valid
    val kafka: KafkaProperties = KafkaProperties()
) {
    data class OutboxTableProperties(
        @NotBlank
        val name: String = "undefined"
    )

    data class KafkaProperties(
        @NotNull
        val enabled: Boolean = false,
        @NotBlank
        val topic: String = "undefined",
        @NotNull
        val timeoutMs: Long = 3,
        @NotNull
        val partitionsCount: Int = 1,
        @NotNull
        val replicasCount: Int = 1
    )
}