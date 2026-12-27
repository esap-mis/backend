package ru.javavlsu.kb.esap.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.javavlsu.kb.esap.domain.core.entity.*;
import ru.javavlsu.kb.esap.domain.JpaAllRepository;
import ru.javavlsu.kb.esap.dto.auth.AuthenticationDTO;
import ru.javavlsu.kb.esap.dto.auth.DoctorRegistration;
import ru.javavlsu.kb.esap.mapper.DoctorMapper;
import ru.javavlsu.kb.esap.util.LoginPasswordGenerator;
import ru.javavlsu.kb.esap.exception.NotFoundException;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class RegistrationService {

    private final JpaAllRepository jpaAllRepository;
    private final PasswordEncoder passwordEncoder;
    private final DoctorMapper doctorMapper;
    private final LoginPasswordGenerator lpg;

    public RegistrationService(JpaAllRepository jpaAllRepository, PasswordEncoder passwordEncoder, DoctorMapper doctorMapper, LoginPasswordGenerator lpg) {
        this.jpaAllRepository = jpaAllRepository;
        this.passwordEncoder = passwordEncoder;
        this.doctorMapper = doctorMapper;
        this.lpg = lpg;
    }

    @Transactional
    public String[] registrationClinic(Clinic clinic, Doctor doctor) throws NotFoundException {
        String login = lpg.generateLogin();
        String password = lpg.generatePassword();
        doctor.setLogin(login);
        doctor.setPassword(passwordEncoder.encode(password));
        doctor.setClinic(clinic);
        doctor.setRole(new HashSet<>());
        doctor.getRole().add(jpaAllRepository.getRoleRepository().findByName(RoleName.ROLE_CHIEF_DOCTOR)
                .orElseThrow(() -> new NotFoundException("Role not found")));
        clinic.setUsers(Collections.singletonList(doctor));
        jpaAllRepository.getClinicRepository().save(clinic);
        return new String[]{login, password};
    }

    @Transactional
    public String[] registrationDoctor(DoctorRegistration doctorDTO, Clinic clinic) throws NotFoundException {
        String login = lpg.generateLogin();
        String password = lpg.generatePassword();
        Doctor doctor = doctorMapper.toDoctor(doctorDTO, jpaAllRepository);
        doctor.setLogin(login);
        doctor.setPassword(passwordEncoder.encode(password));
        doctor.setClinic(clinic);
        jpaAllRepository.getDoctorRepository().save(doctor);
        return new String[] {login, password};
    }

    @Transactional
    public void passwordReset(AuthenticationDTO authenticationDTO) {
        User user = jpaAllRepository.getUserRepository().findByLogin(authenticationDTO.login())
                .orElseThrow(() -> new NotFoundException("Doctor not found"));

        user.setPassword(passwordEncoder.encode(authenticationDTO.password()));
        jpaAllRepository.getUserRepository().save(user);
    }

    @Transactional
    public List<String> getAllRoles() {
        List<Role> roles = jpaAllRepository.getRoleRepository().findAll();
        return roles.stream()
                .map(role -> role.getName().withoutPrefix())
                .collect(Collectors.toList());
    }
}
