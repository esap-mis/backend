package ru.javavlsu.kb.esap.kafka

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.support.KafkaHeaders
import org.springframework.messaging.handler.annotation.Header
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.stereotype.Component
import ru.javavlsu.kb.esap.kafka.events.notifcations.NotificationEvent
import ru.javavlsu.kb.esap.kafka.events.notifcations.PatientCreatedEvent
import ru.javavlsu.kb.esap.service.NotificationService
import ru.javavlsu.kb.esap.service.email.EmailBuilder
import ru.javavlsu.kb.esap.service.email.EmailService
import tools.jackson.databind.json.JsonMapper

@Component
class KafkaConsumer(
    val jsonMapper: JsonMapper,
    val emailService: EmailService,
    val notificationService: NotificationService,
    val emailBuilder: EmailBuilder
) {
    private val log: Logger = LoggerFactory.getLogger(EmailService::class.java)

    @KafkaListener(topics = [$$"${notifications.topic}"], groupId = "notification-service")
    fun consume(
        @Payload message: String,
        @Header(KafkaHeaders.RECEIVED_KEY) key: String
    ) {
        when (key) {
            "welcome_email" -> {
                val event = jsonMapper.readValue(message, PatientCreatedEvent::class.java)
                emailService.sendEmail(emailBuilder.build(event))
            }
            "push_notification" -> {
                val event = jsonMapper.readValue(message, NotificationEvent::class.java)
                notificationService.sendNotificationToUser(event)
            }
            else -> log.warn("Unknown event key: {}", key)
        }
    }
}