package ru.javavlsu.kb.esap.domain.notifications.entity

import jakarta.persistence.*
import ru.javavlsu.kb.esap.domain.core.entity.User

/**
 * UserDeviceToken 23.07.2026 thewyolar
 * Copyright (c) 2026.
 */
@Entity
@Table(name = "user_device_tokens")
class UserDeviceToken (

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(name = "fcm_token", nullable = false)
    val token: String,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    val user: User,

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    var status: TokenStatus = TokenStatus.ACTIVE
)