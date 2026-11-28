package ru.javavlsu.kb.esap.dto.MedicalCardDTO;

import java.time.LocalDate;

public record PatientResponseDTO(
        String firstName,
        String patronymic,
        String lastName,
        LocalDate birthDate,
        int gender,
        String phoneNumber,
        String address
) {
}
