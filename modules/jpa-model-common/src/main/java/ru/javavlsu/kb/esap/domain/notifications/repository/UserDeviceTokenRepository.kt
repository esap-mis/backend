package ru.javavlsu.kb.esap.domain.notifications.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import ru.javavlsu.kb.esap.domain.notifications.entity.UserDeviceToken
import java.util.*

/**
 * UserDeviceTokenRepository 23.07.2026 thewyolar
 * Copyright (c) 2026.
 */
@Repository
interface UserDeviceTokenRepository : JpaRepository<UserDeviceToken, Long> {

    fun getUserDeviceTokensByUserId(userId: Long): List<UserDeviceToken>

    fun existsByTokenAndUserId(token: String, userId: Long): Boolean

    fun findUserDeviceTokenByToken(token: String): Optional<UserDeviceToken>
}
