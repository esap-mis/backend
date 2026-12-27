package ru.javavlsu.kb.esap.mapper;

import org.mapstruct.Mapper;
import ru.javavlsu.kb.esap.domain.core.entity.MedicalCard;
import ru.javavlsu.kb.esap.domain.core.entity.MedicalRecord;
import ru.javavlsu.kb.esap.dto.MedicalCardDTO.MedicalCardResponseDTO;
import ru.javavlsu.kb.esap.dto.MedicalCardDTO.MedicalRecordRequestDTO;

@Mapper(componentModel = "spring")
public interface MedicalCardMapper {
    MedicalRecord toMedicalRecordRequestDTO(MedicalRecordRequestDTO medicalRecordRequestDTO);
    MedicalCardResponseDTO toMedicalCard(MedicalCard medicalCard);
}
