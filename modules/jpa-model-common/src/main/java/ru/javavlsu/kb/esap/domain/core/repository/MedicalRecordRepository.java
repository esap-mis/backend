package ru.javavlsu.kb.esap.domain.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.javavlsu.kb.esap.domain.core.entity.MedicalCard;
import ru.javavlsu.kb.esap.domain.core.entity.MedicalRecord;

import java.util.List;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {

    List<MedicalRecord> findByMedicalCardOrderByDateDesc(MedicalCard medicalCard);

}
