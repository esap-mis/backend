package ru.javavlsu.kb.esap.authservice.domain

import org.springframework.stereotype.Repository
import ru.javavlsu.kb.esap.authservice.domain.repository.RoleRepository
import ru.javavlsu.kb.esap.authservice.domain.repository.UserRepository

@Repository
class JpaAllRepository(
    val roleRepository: RoleRepository,
    val userRepository: UserRepository,
)