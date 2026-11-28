package ru.javavlsu.kb.esap.dto.MedicalCardDTO;

import java.time.LocalDate;
import java.util.List;

public record MedicalRecordResponseDTO(
        Long id,
        String record,
        String fioAndSpecializationDoctor,
        LocalDate date,
        List<AnalysisResponseDTO> analyzes
) {
}
