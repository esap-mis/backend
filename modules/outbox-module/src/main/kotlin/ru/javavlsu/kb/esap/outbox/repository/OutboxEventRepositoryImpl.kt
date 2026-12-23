package ru.javavlsu.kb.esap.outbox.repository

import org.springframework.jdbc.core.BeanPropertyRowMapper
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Component
import ru.javavlsu.kb.esap.outbox.config.OutboxProperties
import ru.javavlsu.kb.esap.outbox.entity.OutboxEvent
import ru.javavlsu.kb.esap.outbox.entity.OutboxStatus
import ru.javavlsu.kb.esap.outbox.factory.OutboxEventFactory
import java.sql.Timestamp
import java.time.Instant

/**
 * OutboxEventRepositoryImpl 21.12.2026 thewyolar
 * Copyright (c) 2026.
 */
@Component
class OutboxEventRepositoryImpl(
    private val jdbcTemplate: NamedParameterJdbcTemplate,
    private val properties: OutboxProperties,
    private val factory: OutboxEventFactory
) : OutboxEventRepository<OutboxEvent> {

    override fun save(event: OutboxEvent): OutboxEvent {
        val sql = """
            INSERT INTO ${properties.table.name}
                (event_type, payload, status, retry_count, available_at, created_at, updated_at)
            VALUES
                (:eventType, :payload, :status, :retryCount, :availableAt, :createdAt, :updatedAt)
            RETURNING id
        """.trimIndent()
        val params = MapSqlParameterSource()
            .addValue("eventType", event.eventType)
            .addValue("payload", event.payload)
            .addValue("status", event.status.name)
            .addValue("retryCount", event.retryCount)
            .addValue("availableAt", Timestamp.from(event.availableAt))
            .addValue("createdAt", Timestamp.from(event.createdAt))
            .addValue("updatedAt", Timestamp.from(event.updatedAt))
        val id = jdbcTemplate.queryForObject(sql, params, Long::class.java)
        event.id = id
        return event
    }

    override fun update(event: OutboxEvent): OutboxEvent {
        val sql = """
            UPDATE ${properties.table.name}
            SET status = :status,
                retry_count = :retryCount,
                available_at = :availableAt,
                updated_at = :updatedAt
            WHERE id = :id
        """.trimIndent()
        val params = MapSqlParameterSource()
            .addValue("status", event.status.name)
            .addValue("retryCount", event.retryCount)
            .addValue("availableAt", Timestamp.from(event.availableAt))
            .addValue("updatedAt", Timestamp.from(event.updatedAt))
            .addValue("id", event.id)
        jdbcTemplate.update(sql, params)
        return event
    }

    override fun findPending(): List<OutboxEvent> {
        val sql = """
            SELECT * FROM ${properties.table.name}
            WHERE status = :status AND available_at <= :now
            ORDER BY created_at ASC
            LIMIT 100
            FOR UPDATE SKIP LOCKED
        """.trimIndent()
        val params = MapSqlParameterSource()
            .addValue("status", OutboxStatus.PENDING.name)
            .addValue("now", Timestamp.from(Instant.now()))
        return jdbcTemplate.query(sql, params) { rs, _ ->
            factory.create(
                id = rs.getLong("id"),
                eventType = rs.getString("event_type"),
                payload = rs.getString("payload"),
                status = OutboxStatus.valueOf(rs.getString("status")),
                retryCount = rs.getInt("retry_count"),
                availableAt = rs.getTimestamp("available_at").toInstant(),
                createdAt = rs.getTimestamp("created_at").toInstant(),
                updatedAt = rs.getTimestamp("updated_at").toInstant()
            )
        }
    }
}