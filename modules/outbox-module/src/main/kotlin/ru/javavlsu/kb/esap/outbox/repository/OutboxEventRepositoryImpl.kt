package ru.javavlsu.kb.esap.outbox.repository

import org.springframework.jdbc.core.BeanPropertyRowMapper
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Component
import ru.javavlsu.kb.esap.outbox.entity.OutboxEvent
import ru.javavlsu.kb.esap.outbox.entity.OutboxStatus
import java.sql.Timestamp
import java.time.Instant

/**
 * OutboxEventRepositoryImpl 21.12.2026 thewyolar
 * Copyright (c) 2026.
 */
@Component
class OutboxEventRepositoryImpl<T : OutboxEvent>(
    private val jdbcTemplate: NamedParameterJdbcTemplate,
    private val entityClass: Class<T>
) : OutboxEventRepository<T> {

    private val tableName: String = entityClass.simpleName
        .replace(Regex("([a-z])([A-Z])"), "$1_$2")
        .lowercase()

    override fun save(event: T): T {
        val sql = """
            UPDATE $tableName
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

    override fun findPending(): List<T> {
        val sql = """
            SELECT * FROM $tableName
            WHERE status = :status AND available_at <= :now
            ORDER BY created_at ASC
            LIMIT 100
            FOR UPDATE SKIP LOCKED
        """.trimIndent()
        val params = MapSqlParameterSource()
            .addValue("status", OutboxStatus.PENDING.name)
            .addValue("now", Timestamp.from(Instant.now()))
        return jdbcTemplate.query(sql, params, BeanPropertyRowMapper(entityClass))
    }
}