package ru.javavlsu.kb.esap.mapper;

import org.mapstruct.Mapper;
import ru.javavlsu.kb.esap.domain.core.entity.Clinic;
import ru.javavlsu.kb.esap.dto.auth.ClinicRegistration;

@Mapper(componentModel = "spring")
public interface ClinicMapper {
    Clinic toClinic(ClinicRegistration clinicRegistration);
}
