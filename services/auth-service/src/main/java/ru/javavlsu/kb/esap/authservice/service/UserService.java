package ru.javavlsu.kb.esap.authservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.javavlsu.kb.esap.authservice.domain.JpaAllRepository;
import ru.javavlsu.kb.esap.authservice.exception.NotFoundException;

import java.util.List;

@Slf4j
@Service
@Transactional(readOnly = true)
public class UserService {

    private final JpaAllRepository jpaAllRepository;

    public UserService(JpaAllRepository jpaAllRepository) {
        this.jpaAllRepository = jpaAllRepository;
    }

    public boolean userExists(String login){
        log.debug("class:UserService, method:userExists, sql:findByLogin");
        return jpaAllRepository.getUserRepository().findByLogin(login).isPresent();
    }

    public List<String> getRoles(String login){
        log.debug("class:UserService, method:getRoles, sql:findByLogin");
        return jpaAllRepository.getUserRepository().findByLogin(login)
                .orElseThrow(() -> new NotFoundException("User not found"))
                .getRole().stream().map(role -> role.getName().name()).toList();
    }

}
