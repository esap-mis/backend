package ru.javavlsu.kb.esap.authservice.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.javavlsu.kb.esap.authservice.domain.model.Role;
import ru.javavlsu.kb.esap.authservice.domain.model.RoleName;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);

    boolean existsByName(RoleName name);
}
