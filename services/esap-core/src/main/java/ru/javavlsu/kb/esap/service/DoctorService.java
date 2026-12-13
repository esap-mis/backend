package ru.javavlsu.kb.esap.service;

import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.javavlsu.kb.esap.domain.core.entity.Clinic;
import ru.javavlsu.kb.esap.domain.core.entity.Doctor;
import ru.javavlsu.kb.esap.domain.JpaAllRepository;
import ru.javavlsu.kb.esap.dto.DoctorDTO;
import ru.javavlsu.kb.esap.dto.DoctorResponseDTO;
import ru.javavlsu.kb.esap.mapper.DoctorMapper;
import ru.javavlsu.kb.esap.exception.NotFoundException;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DoctorService {

    private final EntityManager em;
    private final DoctorMapper doctorMapper;
    private final JpaAllRepository jpaAllRepository;
    private final Logger log = LoggerFactory.getLogger(DoctorService.class);

    public DoctorService(EntityManager em, DoctorMapper doctorMapper, JpaAllRepository jpaAllRepository) {
        this.em = em;
        this.doctorMapper = doctorMapper;
        this.jpaAllRepository = jpaAllRepository;
    }

    public List<Doctor> getAll() {
        return jpaAllRepository.getDoctorRepository().findAll();
    }

    public int getDoctorCountByClinic(Clinic clinic) {
        log.debug("class:DoctorService, method:getDoctorCountByClinic, sql:countDoctorByClinic");
        return jpaAllRepository.getDoctorRepository().countDoctorByClinic(clinic);
    }

    public Page<DoctorDTO> getByClinic(Clinic clinic, int page, int size) {
        log.debug("class:DoctorService, method:getByClinic, sql:findByClinicOrderByIdAsc");
        Page<Doctor> doctors = jpaAllRepository.getDoctorRepository().findByClinicOrderByIdAsc(clinic, PageRequest.of(page, size));
        return doctorMapper.toDoctorDTOPage(doctors);
    }

    public List<DoctorDTO> getDoctorsWithScheduleOnDate(Clinic clinic, LocalDate date) {
        log.debug("class:DoctorService, method:getDoctorsWithScheduleOnDate, sql:findByClinicOrderByIdAsc");
        List<Doctor> doctors = jpaAllRepository.getDoctorRepository().findByClinicAndSchedulesDateOrderByIdAsc(clinic, date);
        return doctorMapper.toDoctorDTOList(doctors);
    }

    public Doctor getById(long id) {
        log.debug("class:DoctorService, method:getById, sql:findById");
        return jpaAllRepository.getDoctorRepository().findById(id).orElseThrow(() -> new NotFoundException("Doctor not found"));
    }

    public Doctor getByLogin(String login) {
        log.debug("class:DoctorService, method:getById, sql:findById");
        return jpaAllRepository.getDoctorRepository().findByLogin(login).orElseThrow(() -> new NotFoundException("Doctor not found"));
    }

    public Doctor refreshDoctor(Doctor doctor) {
        log.debug("class:DoctorService, method:refreshDoctor, sql:merge");
        return em.merge(doctor);
    }

//    public List<String> getRoles(String login){
//        log.debug("class:DoctorService, method:getRoles, sql:findByLogin");
//        return jpaAllRepository.getDoctorRepository().findByLogin(login)
//                .orElseThrow(() -> new NotFoundException("Doctor not found"))
//                .getRole().stream().map(Role::getName).toList();
//    }
//
//    public boolean doctorExists(String login){
//        log.debug("class:DoctorService, method:doctorExists, sql:findByLogin");
//        return jpaAllRepository.getDoctorRepository().findByLogin(login).isPresent();
//    }

    @Transactional
    public void save(Doctor doctor) {
        log.debug("class:DoctorService, method:save, sql:save");
        jpaAllRepository.getDoctorRepository().save(doctor);
    }

    @Transactional
    public Doctor update(Long doctorId, DoctorDTO doctorDTO) {
        log.debug("class:DoctorService, method:update, sql:findById");
        Doctor doctor = jpaAllRepository.getDoctorRepository().findById(doctorId)
                .orElseThrow(() -> new NotFoundException("Doctor with id=" + doctorId + " not found"));
        doctor.setFirstName(doctorDTO.firstName());
        doctor.setPatronymic(doctorDTO.patronymic());
        doctor.setLastName(doctorDTO.lastName());
        doctor.setGender(doctorDTO.gender());
        doctor.setSpecialization(doctorDTO.specialization());
        log.debug("class:DoctorService, method:update, sql:save");
        return jpaAllRepository.getDoctorRepository().save(doctor);
    }

    public List<DoctorResponseDTO> findByFullName(String fullName) {
        log.debug("class:DoctorService, method:findByFullName, sql:findByFullName");
        final List<Doctor> doctors = jpaAllRepository.getDoctorRepository().findByFullName(fullName);
        if (doctors.isEmpty()) {
            throw new NotFoundException("Doctor not found");
        }
        return doctorMapper.toDoctorResponseDTOList(doctors);
    }

    public List<DoctorResponseDTO> findBySpecialization(String specialization) {
        log.debug("class:DoctorService, method:findBySpecialization, sql:findBySpecialization");
        final List<Doctor> doctors = jpaAllRepository.getDoctorRepository().findBySpecialization(specialization);
        if (doctors.isEmpty()) {
            throw new NotFoundException("Doctor not found");
        }
        return doctorMapper.toDoctorResponseDTOList(doctors);
    }
}
