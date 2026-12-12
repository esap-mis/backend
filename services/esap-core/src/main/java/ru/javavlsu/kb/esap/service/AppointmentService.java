package ru.javavlsu.kb.esap.service;

import jakarta.persistence.EntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.javavlsu.kb.esap.domain.core.entity.*;
import ru.javavlsu.kb.esap.domain.core.repository.AppointmentRepository;
import ru.javavlsu.kb.esap.domain.core.repository.AppointmentsCountByDayProjection;
import ru.javavlsu.kb.esap.domain.core.repository.PatientRepository;
import ru.javavlsu.kb.esap.domain.core.repository.ScheduleRepository;
import ru.javavlsu.kb.esap.dto.AppointmentsCountByDayDTO;
import ru.javavlsu.kb.esap.dto.AppointmentDTO;
import ru.javavlsu.kb.esap.dto.DoctorAppointmentDTO;
import ru.javavlsu.kb.esap.dto.PatientAppointmentDTO;
import ru.javavlsu.kb.esap.dto.ScheduleResponseDTO.AppointmentResponseDTO;
import ru.javavlsu.kb.esap.mapper.AppointmentMapper;
import ru.javavlsu.kb.esap.exception.NotCreateException;
import ru.javavlsu.kb.esap.exception.NotFoundException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final ScheduleRepository scheduleRepository;
    private final PatientRepository patientRepository;
    private final AppointmentMapper appointmentMapper;
    private final DoctorService doctorService;
    private final EntityManager em;
    private final ScheduleService scheduleService;

    public AppointmentService(AppointmentRepository appointmentRepository, ScheduleRepository scheduleRepository, PatientRepository patientRepository, AppointmentMapper appointmentMapper, DoctorService doctorService, EntityManager em, ScheduleService scheduleService) {
        this.appointmentRepository = appointmentRepository;
        this.scheduleRepository = scheduleRepository;
        this.patientRepository = patientRepository;
        this.appointmentMapper = appointmentMapper;
        this.doctorService = doctorService;
        this.em = em;
        this.scheduleService = scheduleService;
    }

    @Transactional
    public AppointmentResponseDTO create(AppointmentDTO appointmentDTO, long scheduleId) throws NotCreateException {
        Appointment appointment = appointmentMapper.toAppointment(appointmentDTO);
        appointment.setEndAppointments(appointmentDTO.startAppointments().plusMinutes(30));
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new NotFoundException("Schedule not found"));
        List<Appointment> appointments = appointmentRepository.findBySchedule(schedule);
        if (schedule.getMaxPatientPerDay() == appointments.size()) {
            throw new NotCreateException("No free time found in the schedule");
        }
        appointments = appointmentRepository.findByStartAppointmentsAndDateAndSchedule(appointment.getStartAppointments(), appointment.getDate(), schedule);
        if (!appointments.isEmpty()) {
            throw new NotCreateException("Time is already taken");
        }
        appointment.setSchedule(schedule);
        Patient patient = patientRepository.findById(appointmentDTO.patientId())
                .orElseThrow(() -> new NotFoundException("Patient not found"));
        appointment.setPatient(patient);
        appointment.setDoctor(doctorService.refreshDoctor(schedule.getDoctor()));
        final Appointment savedAppointment = appointmentRepository.save(appointment);
        return appointmentMapper.toAppointmentResponseDTO(savedAppointment);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponseDTO> getLatestAppointments(Integer count, Doctor doctor) {
        Pageable pageable = PageRequest.of(0, count);
        List<Appointment> appointments = appointmentRepository.findLatestAppointments(doctor, LocalDate.now(), pageable).stream().toList();
        return appointmentMapper.toAppointmentResponseDTOList(appointments);
    }

    @Transactional(readOnly = true)
    public List<AppointmentsCountByDayDTO> getAppointmentsCountByDay(Doctor doctor) {
        List<AppointmentsCountByDayProjection> count = appointmentRepository.countAppointmentsByDay(doctor.getClinic());
        return appointmentMapper.toCountAppointmentsByDayDto(count);
    }

    @Transactional(readOnly = true)
    public List<DoctorAppointmentDTO> getAppointmentsForUser(Doctor doctor) {
        List<Appointment> appointments = appointmentRepository.findByDoctor(doctor);
        return appointmentMapper.toDoctorAppointmentDTOList(appointments);
    }

    @Transactional(readOnly = true)
    public List<PatientAppointmentDTO> getAppointmentsForUser(Patient patient) {
        List<Appointment> appointments = appointmentRepository.findByPatient(patient);
        return appointmentMapper.toPatientAppointmentDTOList(appointments);
    }

    @Transactional(readOnly = true)
    public Optional<Appointment> getUpcomingAppointmentByPatient(Patient patient) {
        return appointmentRepository.findUpcomingByPatient(patient, LocalDate.now(), LocalTime.now())
                .stream()
                .findFirst();
    }

    @Transactional(readOnly = true)
    public List<PatientAppointmentDTO> getUpcomingAppointmentsForUser(Patient patient) {
        List<Appointment> appointments = appointmentRepository.findUpcomingByPatient(patient, LocalDate.now(), LocalTime.now());
        return appointmentMapper.toPatientAppointmentDTOList(appointments);
    }

    @Transactional(readOnly = true)
    public List<DoctorAppointmentDTO> getUpcomingAppointmentsForUser(Doctor doctor) {
        List<Appointment> appointments = appointmentRepository.findUpcomingByDoctor(doctor, LocalDate.now(), LocalTime.now());
        return appointmentMapper.toDoctorAppointmentDTOList(appointments);
    }

    @Transactional(readOnly = true)
    public List<PatientAppointmentDTO> getPastAppointmentsForUser(Patient patient) {
        List<Appointment> appointments = appointmentRepository.findPastByPatient(patient, LocalDate.now(), LocalTime.now());
        return appointmentMapper.toPatientAppointmentDTOList(appointments);
    }

    @Transactional(readOnly = true)
    public List<DoctorAppointmentDTO> getPastAppointmentsForUser(Doctor doctor) {
        List<Appointment> appointments = appointmentRepository.findPastByDoctor(doctor, LocalDate.now(), LocalTime.now());
        return appointmentMapper.toDoctorAppointmentDTOList(appointments);
    }

    @Transactional(readOnly = true)
    public List<LocalTime> findAvailableAppointments(Long doctorId, LocalDate date) {
        final Schedule schedule = scheduleService.getDoctorScheduleByDate(doctorId, date);
        final List<LocalTime> bookedTimes = appointmentRepository.findStartTimesByScheduleId(schedule.getId());
        final List<LocalTime> allSlots = generateTimeSlots(schedule.getStartDoctorAppointment(), schedule.getEndDoctorAppointment());
        return allSlots.stream()
                .filter(slot -> !bookedTimes.contains(slot))
                .limit(schedule.getMaxPatientPerDay() - bookedTimes.size())
                .toList();
    }

    private List<LocalTime> generateTimeSlots(LocalTime start, LocalTime end) {
        final List<LocalTime> slots = new ArrayList<>();
        LocalTime current = start;
        while (current.isBefore(end)) {
            slots.add(current);
            current = current.plusMinutes(30);
        }
        return slots;
    }

    @Transactional
    public void cancelAppointment(long id) {
        final Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Appointment with id=" + id + " not found"));
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);
    }
}
