package ru.javavlsu.kb.esap.kafka

import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.stereotype.Component
import ru.javavlsu.kb.esap.dto.NotificationEvent
import ru.javavlsu.kb.esap.dto.PatientCreatedEvent
import ru.javavlsu.kb.esap.dto.TokenRegistrationEvent
import ru.javavlsu.kb.esap.service.NotificationService
import ru.javavlsu.kb.esap.service.UserDeviceTokenService
import ru.javavlsu.kb.esap.service.email.EmailBuilder
import ru.javavlsu.kb.esap.service.email.EmailService

@Component
class KafkaConsumer @Autowired constructor(
    val objectMapper: ObjectMapper,
    val emailService: EmailService,
    val notificationService: NotificationService,
    val userDeviceTokenService: UserDeviceTokenService,
    val emailBuilder: EmailBuilder
) {

    @Throws(JsonProcessingException::class)
    @KafkaListener(topics = ["\${notification.kafka.topic.welcome-email}"], groupId = "notification-service")
    fun consumePatientCreatedEvent(@Payload message: String) {
        val patientCreatedEvent = objectMapper.readValue(message,
            PatientCreatedEvent::class.java)
        val emailContent = emailBuilder.build(patientCreatedEvent)
        emailService.sendEmail(emailContent)
    }

    @Throws(JsonProcessingException::class)
    @KafkaListener(topics = ["\${notification.kafka.topic.token-registration}"], groupId = "notification-service")
    fun consumeTokenRegistrationEvent(@Payload message: String) {
        val tokenRegistrationEvent = objectMapper.readValue(message,
            TokenRegistrationEvent::class.java)
        userDeviceTokenService.saveToken(tokenRegistrationEvent)
    }

    @Throws(JsonProcessingException::class)
    @KafkaListener(topics = ["\${notification.kafka.topic.push-notification}"], groupId = "notification-service")
    fun consumeNotificationEvent(@Payload message: String) {
        val notificationEvent = objectMapper.readValue(message,
            NotificationEvent::class.java)
        notificationService.sendNotificationToUser(notificationEvent)
    }
}