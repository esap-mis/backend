package ru.javavlsu.kb.esap.mapper;

import org.mapstruct.Mapper;
import ru.javavlsu.kb.esap.domain.core.entity.Appointment;
import ru.javavlsu.kb.esap.domain.core.repository.AppointmentsCountByDayProjection;
import ru.javavlsu.kb.esap.dto.AppointmentDTO;
import ru.javavlsu.kb.esap.dto.AppointmentsCountByDayDTO;
import ru.javavlsu.kb.esap.dto.DoctorAppointmentDTO;
import ru.javavlsu.kb.esap.dto.PatientAppointmentDTO;
import ru.javavlsu.kb.esap.dto.ScheduleResponseDTO.AppointmentResponseDTO;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AppointmentMapper {
    Appointment toAppointment(AppointmentDTO appointmentDTO);
    AppointmentDTO toAppointmentDTO(Appointment appointment);
    AppointmentResponseDTO toAppointmentResponseDTO(Appointment appointment);
    List<AppointmentResponseDTO> toAppointmentResponseDTOList(List<Appointment> appointments);
    List<PatientAppointmentDTO> toPatientAppointmentDTOList(List<Appointment> appointments);
    List<DoctorAppointmentDTO> toDoctorAppointmentDTOList(List<Appointment> appointments);
    List<AppointmentsCountByDayDTO> toCountAppointmentsByDayDto(List<AppointmentsCountByDayProjection> count);
}

