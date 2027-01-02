package ru.javavlsu.kb.esap.authservice.web.dto.auth;

import jakarta.validation.Valid;

public record ClinicRegistrationDTO (
        @Valid
        ClinicRegistration clinic,
        @Valid
        DoctorRegistration doctor
) {}
