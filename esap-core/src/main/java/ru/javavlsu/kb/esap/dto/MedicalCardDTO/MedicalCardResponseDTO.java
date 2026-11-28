package ru.javavlsu.kb.esap.dto.MedicalCardDTO;

import java.util.List;

public record MedicalCardResponseDTO(
        Long id,
        List<MedicalRecordResponseDTO> medicalRecord,
        PatientResponseDTO patient
) {
}
