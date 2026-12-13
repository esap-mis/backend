package ru.javavlsu.kb.esap.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.javavlsu.kb.esap.domain.core.entity.Clinic;
import ru.javavlsu.kb.esap.domain.core.entity.Doctor;
import ru.javavlsu.kb.esap.domain.core.entity.Schedule;
import ru.javavlsu.kb.esap.domain.JpaAllRepository;
import ru.javavlsu.kb.esap.dto.ScheduleDTO;
import ru.javavlsu.kb.esap.dto.ScheduleResponseDTO.ScheduleResponseDTO;
import ru.javavlsu.kb.esap.exception.NotCreateException;
import ru.javavlsu.kb.esap.exception.NotFoundException;
import ru.javavlsu.kb.esap.mapper.ScheduleMapper;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ScheduleService {

    private final JpaAllRepository jpaAllRepository;
    private final ScheduleMapper scheduleMapper;

    public ScheduleService(JpaAllRepository jpaAllRepository, ScheduleMapper scheduleMapper) {
        this.jpaAllRepository = jpaAllRepository;
        this.scheduleMapper = scheduleMapper;
    }

    @Transactional
    public Schedule create(ScheduleDTO scheduleDTO) throws NotCreateException {
        Doctor doctor = jpaAllRepository.getDoctorRepository().findById(scheduleDTO.doctorId())
                .orElseThrow(() -> new NotFoundException("Doctor not found"));
        scheduleExistsForDateAndDoctor(scheduleDTO.date(), doctor);
        Schedule schedule = scheduleMapper.toSchedule(scheduleDTO);
        schedule.setDoctor(doctor);
        long minutesBetweenStartAndEnd = schedule.getStartDoctorAppointment().until(schedule.getEndDoctorAppointment(), ChronoUnit.MINUTES);
        if (minutesBetweenStartAndEnd <= 0 && minutesBetweenStartAndEnd % 30 != 0) {
            throw new NotCreateException("Invalid schedule time");
        }
        schedule.setMaxPatientPerDay(((int) minutesBetweenStartAndEnd / 30) + 1);
        return jpaAllRepository.getScheduleRepository().save(schedule);
    }

    @Transactional(readOnly = true)
    public List<Schedule> getAllByDoctorId(Long doctorId) {
        return jpaAllRepository.getScheduleRepository().findAllByDoctorId(doctorId);
    }

    @Transactional(readOnly = true)
    public Schedule getByIdAndDoctor(long id, Doctor doctor) {
        Optional<Schedule> schedule = jpaAllRepository.getScheduleRepository().findByIdAndDoctorOrderByAppointmentStartAppointmentsAsc(id, doctor);
        return schedule.orElseThrow(() -> new NotFoundException("Schedule not found"));
    }

    @Transactional(readOnly = true)
    public List<ScheduleResponseDTO> getSchedulesByDay(LocalDate date, Clinic clinic) {
        List<Schedule> schedules = jpaAllRepository.getScheduleRepository().findAllByClinic(date != null ? date : LocalDate.now(), clinic);
        return scheduleMapper.toScheduleResponseDTOList(schedules);
    }

    @Transactional
    @Scheduled(fixedDelay = 1000 * 60 * 60 * 24 * 7)
    public void copyAndDeleteSchedules() {
        LocalDate today = LocalDate.now();
        LocalDate startOfCurrentWeek = today.with(DayOfWeek.MONDAY);
        LocalDate startOfLastWeek = startOfCurrentWeek.minusWeeks(1);

        List<Schedule> lastWeekSchedules = jpaAllRepository.getScheduleRepository().findSchedulesByDateBetween(startOfLastWeek, startOfCurrentWeek);

        if (!lastWeekSchedules.isEmpty()) {
            List<Schedule> newSchedules = lastWeekSchedules.stream()
                    .filter(schedule -> !scheduleExistsForDateAndDoctor(
                            today.with(DayOfWeek.of(schedule.getDate().getDayOfWeek().getValue())), schedule.getDoctor()))
                    .map(this::copyScheduleForToday)
                    .collect(Collectors.toList());

            jpaAllRepository.getScheduleRepository().saveAll(newSchedules);
        } else {
            for (int i = 0; i < 5; i++) {
                createDefaultSchedules(startOfCurrentWeek.plusDays(i));
            }
        }

        jpaAllRepository.getScheduleRepository().deleteSchedulesByDateBefore(startOfCurrentWeek.minusDays(1));
    }

    private Schedule copyScheduleForToday(Schedule lastWeekSchedule) {
        Schedule newSchedule = new Schedule();
        newSchedule.setDate(lastWeekSchedule.getDate().plusWeeks(1));
        newSchedule.setDoctor(lastWeekSchedule.getDoctor());
        newSchedule.setMaxPatientPerDay(lastWeekSchedule.getMaxPatientPerDay());
        newSchedule.setStartDoctorAppointment(lastWeekSchedule.getStartDoctorAppointment());
        newSchedule.setEndDoctorAppointment(lastWeekSchedule.getEndDoctorAppointment());
        return newSchedule;
    }

    private void createDefaultSchedules(LocalDate date) {
        jpaAllRepository.getDoctorRepository().findAll().forEach(doctor -> {
            if (!scheduleExistsForDateAndDoctor(date, doctor)) {
                Schedule defaultSchedule = new Schedule();
                defaultSchedule.setDoctor(doctor);
                defaultSchedule.setDate(date);

                LocalTime startAppointment = LocalTime.of(8, 0);
                LocalTime endAppointment = LocalTime.of(17, 0);
                defaultSchedule.setStartDoctorAppointment(startAppointment);
                defaultSchedule.setEndDoctorAppointment(endAppointment);
                long minutesBetweenStartAndEnd = startAppointment.until(endAppointment, ChronoUnit.MINUTES);
                defaultSchedule.setMaxPatientPerDay(((int) minutesBetweenStartAndEnd / 30) + 1);

                jpaAllRepository.getScheduleRepository().save(defaultSchedule);
            }
        });
    }

    private boolean scheduleExistsForDateAndDoctor(LocalDate date, Doctor doctor) {
        boolean scheduleExists = jpaAllRepository.getScheduleRepository().existsByDateAndDoctor(date, doctor);
        if (!scheduleExists) {
            return scheduleExists;
        }
        throw new NotCreateException("Schedule already exists for the specified date and doctor");
    }

    public Schedule getDoctorScheduleByDate(Long doctorId, LocalDate date) {
        return jpaAllRepository.getScheduleRepository().findAllByDoctorAndDate(doctorId, date)
                .orElseThrow(() -> new NotFoundException("Schedule not found for doctor with id=" + doctorId + " on date=" + date));
    }
}
