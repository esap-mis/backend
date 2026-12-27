package ru.javavlsu.kb.esap.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.javavlsu.kb.esap.domain.JpaAllRepository;
import ru.javavlsu.kb.esap.domain.core.entity.Doctor;
import ru.javavlsu.kb.esap.domain.core.entity.MedicalCard;
import ru.javavlsu.kb.esap.domain.core.entity.MedicalRecord;
import ru.javavlsu.kb.esap.domain.core.entity.Patient;
import ru.javavlsu.kb.esap.exception.NotFoundException;
import ru.javavlsu.kb.esap.kafka.events.notifcations.NotificationEvent;
import ru.javavlsu.kb.esap.outbox.OutboxNotificationService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class MedicalCardService {
    public static final String ADD_MEDICAL_RECORD_REMINDER_TITLE = "Время проверить медицинскую карту";
    public static final String ADD_MEDICAL_RECORD_REMINDER_BODY_TEMPLATE = "%s добавил новую запись в вашу медицинскую карту. Пожалуйста, проверьте результаты.";
    private final JpaAllRepository jpaAllRepository;
    private final OutboxNotificationService outboxNotificationService;

    private static final String DEFAULT_ANALYSIS_RESULT = "Не готов";

    public MedicalCardService(JpaAllRepository jpaAllRepository, OutboxNotificationService outboxNotificationService) {
        this.jpaAllRepository = jpaAllRepository;
        this.outboxNotificationService = outboxNotificationService;
    }

    //TODO Убрать метод или заменить (используется только для соранения medicalRecord)
    // заменен на getMedicalCardByPatientAndMedicalRecordSpecializationDoctor
    @Deprecated
    public MedicalCard getMedicalCardByPatient(Patient patient) throws NotFoundException {
        return jpaAllRepository.getMedicalCardRepository().findByPatientOrderByMedicalRecordDateDesc(patient).orElseThrow(() -> new NotFoundException("Medical Card not found"));
    }

    public List<MedicalRecord> getMedicalRecordByMedicalCard(MedicalCard medicalCard) throws NotFoundException {
        return jpaAllRepository.getMedicalRecordRepository().findByMedicalCardOrderByDateDesc(medicalCard);
    }

    public MedicalCard getMedicalCardByPatientAndMedicalRecordSpecializationDoctor(Patient patient, String specializationDoctor) throws NotFoundException {
        if(specializationDoctor != null && !specializationDoctor.isBlank()){
            return jpaAllRepository.getMedicalCardRepository()
                    .findMedicalCardByPatientAndMedicalRecordSpecializationDoctor(patient, specializationDoctor)
                    .orElseThrow(() -> new NotFoundException("Medical Card not found"));
        }
        return jpaAllRepository.getMedicalCardRepository().findByPatientOrderByMedicalRecordDateDesc(patient)
                .orElseThrow(() -> new NotFoundException("Medical Card not found"));
    }

    @Transactional
    public void createMedicalRecord(MedicalRecord medicalRecord, MedicalCard medicalCard, Doctor doctor) throws JsonProcessingException {
        medicalRecord.setFioAndSpecializationDoctor(doctor.getSpecialization() + ": " + doctor.getFullName());
        medicalRecord.setMedicalCard(medicalCard);
        medicalRecord.getAnalyzes().forEach(analysis -> analysis.setMedicalRecord(medicalRecord));
        medicalRecord.getAnalyzes().forEach(analysis -> {
            analysis.setMedicalRecord(medicalRecord);
            analysis.setResult(DEFAULT_ANALYSIS_RESULT);
            analysis.setDate(LocalDateTime.now().withNano(0));
        });
        MedicalRecord record = jpaAllRepository.getMedicalRecordRepository().save(medicalRecord);
        sendMedicalRecordAddReminder(record, doctor);
    }

    private void sendMedicalRecordAddReminder(MedicalRecord medicalRecord, Doctor doctor) throws JsonProcessingException {
        final NotificationEvent notificationEvent = new NotificationEvent(
                medicalRecord.getMedicalCard().getPatient().getId(),
                ADD_MEDICAL_RECORD_REMINDER_TITLE,
                String.format(ADD_MEDICAL_RECORD_REMINDER_BODY_TEMPLATE,
                        doctor.getFullName())
        );
        outboxNotificationService.saveEventToOutbox(notificationEvent);
    }
}
