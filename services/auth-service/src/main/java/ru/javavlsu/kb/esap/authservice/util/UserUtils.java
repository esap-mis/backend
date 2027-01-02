package ru.javavlsu.kb.esap.authservice.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import ru.javavlsu.kb.esap.authservice.security.UserDetails;

@Component
public class UserUtils {

    public UserDetails UserDetails(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (UserDetails) authentication.getPrincipal();
    }

}
