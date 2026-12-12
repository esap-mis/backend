package ru.javavlsu.kb.esap.domain.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.javavlsu.kb.esap.domain.core.entity.Analysis;

public interface AnalysisRepository extends JpaRepository<Analysis, Long> {
}
