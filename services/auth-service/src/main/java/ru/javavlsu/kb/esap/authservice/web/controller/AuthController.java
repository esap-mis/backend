package ru.javavlsu.kb.esap.authservice.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import ru.javavlsu.kb.esap.authservice.exception.DeviceLoginException;
import ru.javavlsu.kb.esap.authservice.security.JWTUtil;
import ru.javavlsu.kb.esap.authservice.service.RegistrationService;
import ru.javavlsu.kb.esap.authservice.service.UserService;
import ru.javavlsu.kb.esap.authservice.util.UserUtils;
import ru.javavlsu.kb.esap.authservice.web.dto.auth.AuthenticationDTO;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JWTUtil jwtUtil;
    private final RegistrationService registrationService;
    private final UserUtils userUtils;
    private final UserService userService;

//    @PostMapping("/registration/clinic")
//    public Map<String, String> registrationClinic(@RequestBody @Valid ClinicRegistrationDTO clinicRegistrationDTO,
//                                                  BindingResult bindingResult) {
//        if (bindingResult.hasErrors()) {
//            throw new NotCreateException(ResponseMessageError.createErrorMsg(bindingResult.getFieldErrors()));
//        }
//        String[] loginPassword = registrationService.registrationClinic(clinicMapper.toClinic(clinicRegistrationDTO.clinic()),
//                doctorMapper.toDoctor(clinicRegistrationDTO.doctor()));
//        return Map.of("login", loginPassword[0], "password", loginPassword[1]);
//    }

    @PostMapping("/login")
    public Map<String, String> performLogin(@RequestBody AuthenticationDTO authenticationDTO, HttpServletRequest request) {
        List<String> roles = userService.getRoles(authenticationDTO.login());
        if (roles.stream().anyMatch(role -> role.equals("ROLE_PATIENT")) &&
                !request.getHeader("User-Agent").contains("mobile")) {
            throw new DeviceLoginException("Cannot login from this device");
        }
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(authenticationDTO.login(), authenticationDTO.password());
        authenticationManager.authenticate(authenticationToken);
        String token = jwtUtil.generateToken(authenticationDTO.login());
        return Map.of("jwt", token, "roles", String.join(";", userService.getRoles(authenticationDTO.login())));
    }

    @PostMapping("/password/reset")
    public ResponseEntity<HttpStatus> passwordReset(@RequestBody AuthenticationDTO authenticationDTO) {
        registrationService.passwordReset(authenticationDTO);
        return ResponseEntity.ok(HttpStatus.OK);
    }

//    @PostMapping("/registration/doctor")
//    @PreAuthorize("hasRole('CHIEF_DOCTOR')")
//    public Map<String, String> registrationDoctor(@RequestBody @Valid DoctorRegistration doctorRegistration) {
//        Doctor doctor = (Doctor) userUtils.UserDetails().getUser();
//        String[] loginPassword = registrationService.registrationDoctor(doctorRegistration, doctor.getClinic());
//        return Map.of("login", loginPassword[0], "password", loginPassword[1]);
//    }

    @GetMapping("/roles")
    public ResponseEntity<List<String>> getAllRoles() {
        return ResponseEntity.ok(registrationService.getAllRoles());
    }
}
