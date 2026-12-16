package ru.javavlsu.kb.esap.kafka

import org.springframework.kafka.annotation.KafkaListener
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.stereotype.Component
import ru.javavlsu.kb.esap.kafka.events.notifcations.NotificationEvent
import ru.javavlsu.kb.esap.kafka.events.notifcations.PatientCreatedEvent
import ru.javavlsu.kb.esap.service.NotificationService
import ru.javavlsu.kb.esap.service.email.EmailBuilder
import ru.javavlsu.kb.esap.service.email.EmailService
import tools.jackson.databind.ObjectMapper

@Component
class KafkaConsumer(
    val objectMapper: ObjectMapper,
    val emailService: EmailService,
    val notificationService: NotificationService,
    val emailBuilder: EmailBuilder
) {

    @KafkaListener(topics = ["\${notification.kafka.topic.welcome-email}"], groupId = "notification-service")
    fun consumePatientCreatedEvent(@Payload message: String) {
        val patientCreatedEvent = objectMapper.readValue(message,
            PatientCreatedEvent::class.java)
        val emailContent = emailBuilder.build(patientCreatedEvent)
        emailService.sendEmail(emailContent)
    }

    @KafkaListener(topics = ["\${notification.kafka.topic.push-notification}"], groupId = "notification-service")
    fun consumeNotificationEvent(@Payload message: String) {
        val notificationEvent = objectMapper.readValue(message,
            NotificationEvent::class.java)
        notificationService.sendNotificationToUser(notificationEvent)
    }
}