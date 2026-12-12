package ru.javavlsu.kb.esap.domain.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.javavlsu.kb.esap.domain.core.entity.Clinic;
import ru.javavlsu.kb.esap.domain.core.entity.Doctor;
import ru.javavlsu.kb.esap.domain.core.entity.Schedule;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    List<Schedule> findAllByDoctorId(Long id);

    @Query("SELECT s FROM Schedule s WHERE s.doctor.id = :doctorId AND s.date = :date")
    Optional<Schedule> findAllByDoctorAndDate(@Param("doctorId") Long doctorId, @Param("date") LocalDate date);

    @Query("SELECT s FROM Schedule s WHERE s.doctor.clinic = :clinic AND s.date = :date")
    List<Schedule> findAllByClinic(@Param("date") LocalDate date, @Param("clinic") Clinic clinic);

    @Query("SELECT s FROM Schedule s JOIN FETCH s.appointments a WHERE s.doctor = :doctor AND s.id = :id ORDER BY a.startAppointments ASC")
    Optional<Schedule> findByIdAndDoctorOrderByAppointmentStartAppointmentsAsc(@Param("id") Long id, @Param("doctor") Doctor doctor);

    void deleteSchedulesByDateBefore(LocalDate date);

    List<Schedule> findSchedulesByDateBetween(LocalDate lastWeek, LocalDate today);

    boolean existsByDateAndDoctor(LocalDate date, Doctor doctor);
}
