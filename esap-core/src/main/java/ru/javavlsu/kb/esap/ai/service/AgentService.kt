package ru.javavlsu.kb.esap.ai.service

import lombok.extern.slf4j.Slf4j
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.chat.client.ChatClient.AdvisorSpec
import org.springframework.ai.chat.client.ChatClient.PromptSystemSpec
import org.springframework.ai.chat.memory.ChatMemory
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux
import ru.javavlsu.kb.esap.service.PatientService
import java.util.function.Consumer

@Slf4j
@Service
class AgentService(
    private val chatClient: ChatClient,
    private val patientService: PatientService
) {
    private val log: Logger = LoggerFactory.getLogger(AgentService::class.java)

    fun processMessage(conversationId: String, message: String, patientId: Long?): String? {
        log.info(
            "Processing message: conversationId={}, patientId={}, message='{}'",
            conversationId,
            patientId,
            message
        )
        val pId = if (patientId != null) patientId.toString() else "unknown"
        var pFullNameRaw = "unknown"
        if (patientId != null) {
            try {
                pFullNameRaw = patientService.getById(patientId).getFullName()
            } catch (e: Exception) {
                log.warn("Could not get patient full name for ID {}: {}", patientId, e.message)
            }
        }
        val pFullName = pFullNameRaw
        return chatClient.prompt()
            .system(Consumer { s: PromptSystemSpec? ->
                s!!.param("patient_id", pId)
                    .param("patient_full_name", pFullName)
            })
            .user(message)
            .advisors(Consumer { advisor: AdvisorSpec? ->
                advisor!!.param(ChatMemory.CONVERSATION_ID, conversationId)
            })
            .call()
            .content()
    }

    fun processMessageStream(conversationId: String, message: String, patientId: Long?): Flux<String> {
        log.info(
            "Processing message: conversationId={}, patientId={}, message='{}'",
            conversationId,
            patientId,
            message
        )
        val pId = if (patientId != null) patientId.toString() else "unknown"
        var pFullNameRaw = "unknown"
        if (patientId != null) {
            try {
                pFullNameRaw = patientService.getById(patientId).getFullName()
            } catch (e: Exception) {
                log.warn("Could not get patient full name for ID {}: {}", patientId, e.message)
            }
        }
        val pFullName = pFullNameRaw
        return chatClient.prompt()
            .system(Consumer { s: PromptSystemSpec? ->
                s!!.param("patient_id", pId)
                    .param("patient_full_name", pFullName)
            })
            .user(message)
            .advisors(Consumer { advisor: AdvisorSpec? ->
                advisor!!.param(ChatMemory.CONVERSATION_ID, conversationId)
            })
            .stream()
            .content()
    }
}
