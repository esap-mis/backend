package ru.javavlsu.kb.esap.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.javavlsu.kb.esap.domain.JpaAllRepository
import ru.javavlsu.kb.esap.domain.core.entity.User
import ru.javavlsu.kb.esap.domain.notifications.entity.UserDeviceToken
import ru.javavlsu.kb.esap.exception.NotCreateException
import ru.javavlsu.kb.esap.exception.NotFoundException

/**
 * UserDeviceTokenService 23.07.2026 thewyolar
 * Copyright (c) 2026.
 */
@Service
class UserDeviceTokenService(
    val jpaAllRepository: JpaAllRepository
) {
    @Transactional
    fun saveToken(user: User, token: String) {
        val userId = user.id
        if (jpaAllRepository.userDeviceTokenRepository.existsByTokenAndUserId(token, userId)) {
            throw NotCreateException("This token already exists")
        }

        val user = jpaAllRepository.userRepository.findById(userId).orElse(null)
            ?: throw NotFoundException("This user does not exist")

        jpaAllRepository.userDeviceTokenRepository.save(
            UserDeviceToken(
                user = user,
                token = token
            )
        )
    }
}