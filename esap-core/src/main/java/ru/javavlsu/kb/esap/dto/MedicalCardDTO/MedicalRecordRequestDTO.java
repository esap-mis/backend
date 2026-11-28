package ru.javavlsu.kb.esap.dto.MedicalCardDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.javavlsu.kb.esap.model.Analysis;

import java.time.LocalDate;
import java.util.List;

public record MedicalRecordRequestDTO(
        String record,
        @NotBlank @NotNull String fioAndSpecializationDoctor,
        LocalDate date,
        List<Analysis> analyzes
) {
}
