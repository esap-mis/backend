package ru.javavlsu.kb.esap.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.javavlsu.kb.esap.domain.JpaAllRepository
import ru.javavlsu.kb.esap.domain.notifications.entity.TokenStatus
import ru.javavlsu.kb.esap.domain.notifications.entity.UserDeviceToken
import ru.javavlsu.kb.esap.dto.TokenRegistrationEvent
import ru.javavlsu.kb.esap.exception.TokenCreateException

/**
 * UserDeviceTokenService 23.07.2026 thewyolar
 * Copyright (c) 2026.
 */
@Service
class UserDeviceTokenService(
    val jpaAllRepository: JpaAllRepository
) {

    @Transactional(readOnly = true)
    fun getUserDeviceTokensByUserId(userId: Long): List<UserDeviceToken> {
        return jpaAllRepository.userDeviceTokenRepository.getUserDeviceTokensByUserId(userId)
    }

    @Transactional
    fun saveToken(tokenRegistrationEvent: TokenRegistrationEvent) {
        val userId = tokenRegistrationEvent.userId
        val token = tokenRegistrationEvent.token

        if (jpaAllRepository.userDeviceTokenRepository.existsByTokenAndUserId(token, userId)) {
            throw TokenCreateException("This token already exists")
        }

        val user = jpaAllRepository.userRepository.findById(userId).orElse(null)
            ?: throw TokenCreateException("This user does not exist")

        jpaAllRepository.userDeviceTokenRepository.save(
            UserDeviceToken(
                user = user,
                token = token
            )
        )
    }

    @Transactional
    fun disableToken(token: String) {
        val deviceToken = jpaAllRepository.userDeviceTokenRepository.findUserDeviceTokenByToken(token)
            .orElseThrow { TokenCreateException("Token=$token not found") }
        deviceToken.status = TokenStatus.INACTIVE
        jpaAllRepository.userDeviceTokenRepository.save(deviceToken)
    }
}