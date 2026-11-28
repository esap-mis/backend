package ru.javavlsu.kb.esap.ai.service

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.ai.tool.annotation.Tool
import org.springframework.ai.tool.annotation.ToolParam
import org.springframework.stereotype.Service
import ru.javavlsu.kb.esap.dto.AppointmentDTO
import ru.javavlsu.kb.esap.dto.CurrentDateTime
import ru.javavlsu.kb.esap.mapper.MedicalCardMapper
import ru.javavlsu.kb.esap.mapper.ScheduleMapper
import ru.javavlsu.kb.esap.model.Patient
import ru.javavlsu.kb.esap.service.*
import ru.javavlsu.kb.esap.util.UserUtils
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Service
class AgentTools(
    private val doctorService: DoctorService,
    private val patientService: PatientService,
    private val scheduleService: ScheduleService,
    private val appointmentService: AppointmentService,
    private val scheduleMapper: ScheduleMapper,
    private val medicalCardService: MedicalCardService,
    private val medicalCardMapper: MedicalCardMapper,
    private val userUtils: UserUtils
) {
    private val log: Logger = LoggerFactory.getLogger(AgentTools::class.java)

    @Tool(description = "Получить историю болезни (медицинскую карту) текущего авторизованного пациента")
    fun getMyMedicalHistory(): String {
        log.info("Get medical history for current user")
        return try {
            val user = userUtils.UserDetails().user
            if (user !is Patient) {
                return "Вы не авторизованы как пациент. Пожалуйста, войдите в систему."
            }
            val medicalCard = medicalCardMapper.toMedicalCard(medicalCardService.getMedicalCardByPatient(user))
            if (medicalCard?.medicalRecord.isNullOrEmpty()) {
                "Ваша медицинская карта пуста."
            } else {
                "История болезни пациента ${user.lastName} ${user.firstName}: ${medicalCard.medicalRecord}"
            }
        } catch (e: Exception) {
            log.error("Error getting current patient medical history", e)
            "Произошла ошибка при получении вашей медицинской карты: ${e.message}"
        }
    }

    @Tool(description = "Получить список моих предстоящих записей на прием (включая отмененные)")
    fun getMyUpcomingAppointments(): String {
        log.info("Get upcoming appointments for current user")
        return try {
            val user = userUtils.UserDetails().user
            if (user !is Patient) {
                return "Вы не авторизованы как пациент."
            }
            val appointments = appointmentService.getAppointmentsForUser(user)
            if (appointments.isEmpty()) {
                "У вас нет записей на прием."
            } else {
                "Ваши записи (CONFIRMED - активна, CANCELLED - отменена): $appointments"
            }
        } catch (e: Exception) {
            log.error("Error getting current patient upcoming appointments", e)
            "Произошла ошибка при получении ваших записей: ${e.message}"
        }
    }

    @Tool(description = "Записаться на прием к врачу (для текущего авторизованного пациента)")
    fun bookMyselfForAppointment(
        @ToolParam(description = "ID расписания врача") scheduleId: Long,
        @ToolParam(description = "Дата в формате ГГГГ-ММ-ДД") date: String,
        @ToolParam(description = "Время начала в формате ЧЧ:ММ (например, 09:00 или 14:30)") time: String
    ): String {
        log.info("Book appointment for current user: scheduleId={}, date={}, time={}", scheduleId, date, time)
        return try {
            val user = userUtils.UserDetails().user
            if (user !is Patient) {
                return "Вы не авторизованы как пациент."
            }
            val localDate = LocalDate.parse(date, DateTimeFormatter.ISO_DATE)
            val localTime = LocalTime.parse(time, DateTimeFormatter.ofPattern("HH:mm"))

            val appointmentDTO = AppointmentDTO(user.id, localDate, localTime)
            val response = appointmentService.create(appointmentDTO, scheduleId)
            "Запись успешно создана: $response"
        } catch (e: Exception) {
            log.error("Error booking appointment for current user", e)
            "Не удалось создать запись: ${e.message}"
        }
    }

    @Tool(description = "Найти доступные места для записи к врачу по специальности и дате")
    fun findAvailableAppointmentsByFullName(
        @ToolParam(description = "Фамилия, имя или отчество врача") fullName: String,
        @ToolParam(description = "Дата в формате ГГГГ-ММ-ДД") date: String
    ): String {
        log.info("Find available times for new appointment: fullName={}, date={}", fullName, date)
        return try {
            val searchDate = LocalDate.parse(date, DateTimeFormatter.ISO_DATE)
            val doctors = doctorService.findByFullName(fullName)
            val availableTimes = doctors.flatMap { doctor ->
                appointmentService.findAvailableAppointments(doctor.id(), searchDate)
            }
            if (availableTimes.isEmpty()) "Свободных слотов не найдено." else availableTimes.toString()
        } catch (e: Exception) {
            log.error("Error finding available appointments by full name", e)
            "Произошла ошибка при поиске доступных слотов: ${e.message}"
        }
    }

    @Tool(description = "Найти доступные места для записи к врачу по специальности и дате")
    fun findAvailableAppointmentsBySpec(
        @ToolParam(description = "Специальность врача (например: терапевт, хирург, окулист)") specialization: String,
        @ToolParam(description = "Дата в формате ГГГГ-ММ-ДД") date: String
    ): String {
        log.info("Find available times for new appointment: specialization={}, date={}", specialization, date)
        return try {
            val searchDate = LocalDate.parse(date, DateTimeFormatter.ISO_DATE)
            val doctors = doctorService.findBySpecialization(specialization)
            val availableTimes = doctors.flatMap { doctor ->
                appointmentService.findAvailableAppointments(doctor.id(), searchDate)
            }
            if (availableTimes.isEmpty()) "Свободных слотов не найдено." else availableTimes.toString()
        } catch (e: Exception) {
            log.error("Error finding available appointments by specialization", e)
            "Произошла ошибка при поиске доступных слотов: ${e.message}"
        }
    }

    @Tool(description = "Найти врача по ФИО")
    fun findDoctorByFullName(
        @ToolParam(
            description = """
                Полное имя врача. 
                ВАЖНО: Сначала указывайте фамилию, затем имя, в конце отчество.
                Например: "Иванов Иван Иванович" или "Петрова Анна"
               """
        )
        fullName: String
    ): String {
        log.info("Find doctor by full name={}", fullName)
        return try {
            val doctors = doctorService.findByFullName(fullName)
            if (doctors.isEmpty()) "Врачи не найдены." else doctors.toString()
        } catch (e: Exception) {
            log.error("Error finding doctor by full name", e)
            "Произошла ошибка при поиске врача: ${e.message}"
        }
    }

    @Tool(description = "Найти врача по специальности")
    fun findDoctorBySpecialization(
        @ToolParam(description = "Специальность врача для поиска") specialization: String
    ): String {
        log.info("Find doctor by specialization={}", specialization)
        return try {
            val doctors = doctorService.findBySpecialization(specialization)
            if (doctors.isEmpty()) "Врачи по данной специальности не найдены." else doctors.toString()
        } catch (e: Exception) {
            log.error("Error finding doctor by specialization", e)
            "Произошла ошибка при поиске врача: ${e.message}"
        }
    }

    @Tool(
        description = "Записать пациента на прием к врачу. " +
                "Используйте этот инструмент, когда пациент хочет записаться на конкретное время."
    )
    fun createAppointment(
        @ToolParam(description = "ID расписания врача. Можно получить через поиск расписания") scheduleId: Long,
        @ToolParam(description = "Детали записи: ID пациента, желаемые дата и время начала") appointmentDTO: AppointmentDTO
    ): String {
        log.info("Create appointment: scheduleId={}, DTO={}", scheduleId, appointmentDTO)
        return try {
            val response = appointmentService.create(appointmentDTO, scheduleId)
            "Запись успешно создана: $response"
        } catch (e: Exception) {
            log.error("Error creating appointment", e)
            "Не удалось создать запись: ${e.message}"
        }
    }

    @Tool(description = "Отменить существующую запись на прием. Используется как для своих записей, так и при отмене по просьбе.")
    fun cancelAppointment(
        @ToolParam(description = "ID записи") appointmentId: Long
    ): String {
        log.info("Cancel appointment: ID={}", appointmentId)
        return try {
            appointmentService.cancelAppointment(appointmentId)
            "Запись #$appointmentId успешно отменена (статус изменен на CANCELLED)."
        } catch (e: Exception) {
            log.error("Error cancelling appointment", e)
            "Произошла ошибка при отмене записи: ${e.message}"
        }
    }

    @Tool(description = "Получить историю болезни (медицинскую карту) пациента по его ID")
    fun getPatientMedicalHistory(
        @ToolParam(description = "ID пациента") patientId: Long
    ): String {
        log.info("Get medical history for patientId={}", patientId)
        return try {
            val patient = patientService.getById(patientId)
            val medicalCard = medicalCardMapper.toMedicalCard(medicalCardService.getMedicalCardByPatient(patient))
            if (medicalCard?.medicalRecord.isNullOrEmpty()) {
                "Медицинская карта пуста или не найдена."
            } else {
                "История болезни пациента ${patient.lastName} ${patient.firstName}: ${medicalCard.medicalRecord}"
            }
        } catch (e: Exception) {
            log.error("Error getting patient medical history", e)
            "Произошла ошибка при получении медицинской карты: ${e.message}"
        }
    }

    @Tool(description = "Получить расписание врача на конкретную дату")
    fun getDoctorSchedule(
        @ToolParam(description = "ID врача") doctorId: Long,
        @ToolParam(description = "Дата в формате ГГГГ-ММ-ДД") date: String
    ): String {
        log.info("Get doctor with id={} schedule by date={}", doctorId, date)
        return try {
            val scheduleDate = LocalDate.parse(date, DateTimeFormatter.ISO_DATE)
            val doctorSchedule = scheduleService.getDoctorScheduleByDate(doctorId, scheduleDate)
                ?: return "Расписание не найдено на указанную дату."
            scheduleMapper.toScheduleResponseDTO(doctorSchedule).toString()
        } catch (e: Exception) {
            log.error("Error getting doctor schedule", e)
            "Произошла ошибка при получении расписания: ${e.message}"
        }
    }

    @Tool(description = "Найти пациента по ФИО")
    fun findPatientByFullName(
        @ToolParam(
            description = """
                Полное имя пациента. 
                ВАЖНО: Сначала указывайте фамилию, затем имя, в конце отчество.
                Например: "Иванов Иван Иванович" или "Петрова Анна"
               """
        )
        fullName: String
    ): String {
        log.info("Find patient by full name={}", fullName)
        return try {
            val patients = patientService.findByFullName(fullName)
            if (patients.isEmpty()) "Пациенты не найдены." else patients.toString()
        } catch (e: Exception) {
            log.error("Error finding patient by full name", e)
            "Произошла ошибка при поиске пациента: ${e.message}"
        }
    }

    @Tool(description = "Получить текущую дату и время. Используй для определения 'сегодня', 'завтра', 'сейчас'")
    fun getCurrentDateTime(): String {
        return try {
            val now = LocalDateTime.now()
            log.info("Запрос текущего времени: {}", now)
            val currentDateTime = CurrentDateTime(
                now.format(DateTimeFormatter.ISO_DATE),
                now.format(DateTimeFormatter.ofPattern("HH:mm")),
                now.dayOfWeek.toString(),
                now
            )
            currentDateTime.toString()
        } catch (e: Exception) {
            log.error("Error getting current date time", e)
            "Ошибка при получении текущего времени: ${e.message}"
        }
    }
}
