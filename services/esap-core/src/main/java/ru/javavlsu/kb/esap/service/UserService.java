package ru.javavlsu.kb.esap.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.javavlsu.kb.esap.domain.core.repository.UserRepository;
import ru.javavlsu.kb.esap.exception.NotFoundException;

import java.util.List;

@Slf4j
@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean userExists(String login){
        log.debug("class:UserService, method:userExists, sql:findByLogin");
        return userRepository.findByLogin(login).isPresent();
    }

    public List<String> getRoles(String login){
        log.debug("class:UserService, method:getRoles, sql:findByLogin");
        return userRepository.findByLogin(login)
                .orElseThrow(() -> new NotFoundException("User not found"))
                .getRole().stream().map(role -> role.getName().name()).toList();
    }

}
