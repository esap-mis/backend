package ru.javavlsu.kb.esap.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.javavlsu.kb.esap.domain.core.entity.Clinic;
import ru.javavlsu.kb.esap.domain.JpaAllRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ClinicService {

    
    private final JpaAllRepository jpaAllRepository;

    public ClinicService(JpaAllRepository jpaAllRepository, DoctorService doctorService) {
        this.jpaAllRepository = jpaAllRepository;
    }

    public List<Clinic> getAll() { 
        return jpaAllRepository.getClinicRepository().findAll(); 
    }

}
