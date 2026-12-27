package ru.javavlsu.kb.esap.domain

import org.springframework.stereotype.Repository
import ru.javavlsu.kb.esap.domain.core.repository.AnalysisRepository
import ru.javavlsu.kb.esap.domain.core.repository.AppointmentRepository
import ru.javavlsu.kb.esap.domain.core.repository.ClinicRepository
import ru.javavlsu.kb.esap.domain.core.repository.DoctorRepository
import ru.javavlsu.kb.esap.domain.core.repository.MedicalCardRepository
import ru.javavlsu.kb.esap.domain.core.repository.MedicalRecordRepository
import ru.javavlsu.kb.esap.domain.core.repository.PatientRepository
import ru.javavlsu.kb.esap.domain.core.repository.RoleRepository
import ru.javavlsu.kb.esap.domain.core.repository.ScheduleRepository
import ru.javavlsu.kb.esap.domain.core.repository.UserRepository
import ru.javavlsu.kb.esap.domain.notifications.repository.UserDeviceTokenRepository

@Repository
class JpaAllRepository(
    val analysisRepository: AnalysisRepository,
    val appointmentRepository: AppointmentRepository,
    val clinicRepository: ClinicRepository,
    val doctorRepository: DoctorRepository,
    val medicalCardRepository: MedicalCardRepository,
    val medicalRecordRepository: MedicalRecordRepository,
    val patientRepository: PatientRepository,
    val roleRepository: RoleRepository,
    val scheduleRepository: ScheduleRepository,
    val userRepository: UserRepository,
    val userDeviceTokenRepository: UserDeviceTokenRepository
)