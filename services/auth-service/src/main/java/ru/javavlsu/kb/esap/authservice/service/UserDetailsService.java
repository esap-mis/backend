package ru.javavlsu.kb.esap.authservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.javavlsu.kb.esap.authservice.domain.JpaAllRepository;
import ru.javavlsu.kb.esap.authservice.domain.model.User;
import ru.javavlsu.kb.esap.authservice.exception.NotFoundException;

import java.util.Optional;

@Slf4j
@Service
public class UserDetailsService implements org.springframework.security.core.userdetails.UserDetailsService {

    private final JpaAllRepository jpaAllRepository;

    public UserDetailsService(JpaAllRepository jpaAllRepository) {
        this.jpaAllRepository = jpaAllRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws NotFoundException {
        log.debug("class:UserDetailsService, method:loadUserByUsername, sql:findByLogin");
        Optional<User> user = jpaAllRepository.getUserRepository().findByLogin(username);
        if (user.isEmpty()) {
            throw new NotFoundException("User not found");
        }
        return new ru.javavlsu.kb.esap.authservice.security.UserDetails(user.get());
    }

}
