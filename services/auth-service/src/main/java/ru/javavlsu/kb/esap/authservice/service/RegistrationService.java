package ru.javavlsu.kb.esap.authservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.javavlsu.kb.esap.authservice.domain.JpaAllRepository;
import ru.javavlsu.kb.esap.authservice.domain.model.Role;
import ru.javavlsu.kb.esap.authservice.domain.model.User;
import ru.javavlsu.kb.esap.authservice.exception.NotFoundException;
import ru.javavlsu.kb.esap.authservice.util.LoginPasswordGenerator;
import ru.javavlsu.kb.esap.authservice.web.dto.auth.AuthenticationDTO;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RegistrationService {

    private final JpaAllRepository jpaAllRepository;
    private final PasswordEncoder passwordEncoder;
    private final LoginPasswordGenerator lpg;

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
