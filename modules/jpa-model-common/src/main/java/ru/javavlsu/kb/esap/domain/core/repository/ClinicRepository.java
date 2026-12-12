package ru.javavlsu.kb.esap.domain.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.javavlsu.kb.esap.domain.core.entity.Clinic;

public interface ClinicRepository extends JpaRepository<Clinic, Long> {

//    Optional<Doctor> findByLogin(String login);

}
